package com.plantcare.service;

import com.google.gson.*;
import com.plantcare.model.DiagnosisResult;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Service providing real vision-based plant health diagnosis and species identification
 * via the Google Gemini REST API (generateContent endpoint).
 *
 * Configured strictly through environment variables:
 *  - GEMINI_API_KEY: Required for API access.
 *  - GEMINI_MODEL: Optional model override (defaults to current Gemini Flash model).
 */
public class GeminiService {

    // Default current Flash model supporting multimodal image inputs
    public static final String DEFAULT_MODEL = "gemini-3.5-flash";
    private static final String API_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final HttpClient httpClient;
    private final Gson gson;

    public GeminiService() {
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20))
            .build();
        this.gson = new Gson();
    }

    /**
     * Package-private constructor for unit testing with custom HttpClient or configuration.
     */
    GeminiService(HttpClient httpClient) {
        this.httpClient = httpClient;
        this.gson = new Gson();
    }

    /**
     * Checks if a non-blank GEMINI_API_KEY environment variable is configured.
     */
    public boolean isConfigured() {
        String key = getApiKey();
        return key != null && !key.trim().isEmpty();
    }

    /**
     * Returns the configured API key from environment or local .env file.
     */
    public String getApiKey() {
        String key = System.getenv("GEMINI_API_KEY");
        if (key != null && !key.trim().isEmpty()) {
            return key.trim();
        }
        return readFromEnvFile("GEMINI_API_KEY");
    }

    /**
     * Returns the model name from GEMINI_MODEL env var or .env file, or DEFAULT_MODEL if unset.
     */
    public String getModelName() {
        String model = System.getenv("GEMINI_MODEL");
        if (model != null && !model.trim().isEmpty()) {
            return model.trim();
        }
        String envFileModel = readFromEnvFile("GEMINI_MODEL");
        if (envFileModel != null && !envFileModel.trim().isEmpty()) {
            return envFileModel.trim();
        }
        return DEFAULT_MODEL;
    }

    private static String readFromEnvFile(String keyName) {
        String[] possiblePaths = {
            ".env",
            "../.env",
            "backend/.env",
            System.getProperty("user.dir") + File.separator + ".env"
        };
        for (String path : possiblePaths) {
            File f = new File(path);
            if (f.exists() && f.isFile()) {
                try (BufferedReader br = new BufferedReader(new FileReader(f, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        line = line.trim();
                        if (line.startsWith("#") || line.isEmpty()) continue;
                        int eq = line.indexOf('=');
                        if (eq > 0) {
                            String k = line.substring(0, eq).trim();
                            if (k.equals(keyName)) {
                                String val = line.substring(eq + 1).trim();
                                if ((val.startsWith("\"") && val.endsWith("\"")) || (val.startsWith("'") && val.endsWith("'"))) {
                                    val = val.substring(1, val.length() - 1);
                                }
                                if (!val.isEmpty()) return val;
                            }
                        }
                    }
                } catch (Exception ignored) {}
            }
        }
        return null;
    }

    /**
     * Executes vision-based diagnosis on the provided image base64.
     *
     * @param imageBase64 Base64-encoded image data (with or without data URL prefix).
     * @param mimeType    MIME type (e.g. image/jpeg, image/png, image/webp).
     * @param userSpecies Optional species selected by user.
     * @param userSymptom Optional symptom selected by user.
     * @return DiagnosisResult parsed from structured Gemini output.
     * @throws GeminiException on missing credentials, quota limits, network issues, or malformed data.
     */
    public DiagnosisResult diagnose(String imageBase64, String mimeType, String userSpecies, String userSymptom) throws GeminiException {
        String apiKey = getApiKey();
        if (apiKey == null || apiKey.trim().isEmpty()) {
            throw new GeminiException("no_api_key", "GEMINI_API_KEY environment variable is not configured.");
        }

        String cleanedData = cleanBase64(imageBase64);
        if (cleanedData.isEmpty()) {
            throw new GeminiException("invalid_response", "Image base64 data is empty.");
        }

        String validMime = (mimeType != null && !mimeType.trim().isEmpty()) ? mimeType.trim() : "image/jpeg";
        String model = getModelName();
        String url = String.format(API_BASE_URL, model);

        String requestBodyJson = buildRequestBody(cleanedData, validMime, userSpecies, userSymptom);

        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .header("Content-Type", "application/json; charset=UTF-8")
            .timeout(Duration.ofSeconds(20))
            .POST(HttpRequest.BodyPublishers.ofString(requestBodyJson, StandardCharsets.UTF_8));

        // Send key strictly via x-goog-api-key header (Google Gemini API requirement)
        reqBuilder.header("x-goog-api-key", apiKey.trim());

        HttpRequest request = reqBuilder.build();

        HttpResponse<String> response = null;
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            } catch (HttpTimeoutException e) {
                if (attempt == 2) throw new GeminiException("network", "Connection or read timed out communicating with Gemini API.", e);
            } catch (IOException e) {
                if (attempt == 2) throw new GeminiException("network", "Network error connecting to Gemini API: " + e.getMessage(), e);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new GeminiException("network", "Request interrupted while communicating with Gemini API.", e);
            }

            if (response != null && response.statusCode() == 503 && attempt == 1) {
                try {
                    Thread.sleep(1500);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new GeminiException("network", "Request interrupted while waiting to retry Gemini API.", ie);
                }
                continue;
            }
            break;
        }

        if (response == null) {
            throw new GeminiException("network", "Failed to obtain response from Gemini API.");
        }

        int statusCode = response.statusCode();
        String responseBody = response.body();

        if (statusCode == 429) {
            throw new GeminiException("quota", "Gemini API quota or rate limit exceeded (HTTP 429).");
        } else if (statusCode == 400 || statusCode == 401 || statusCode == 403) {
            throw new GeminiException("invalid_key", "Gemini API authentication failed or bad request (HTTP " + statusCode + ").");
        } else if (statusCode >= 500) {
            throw new GeminiException("network", "Gemini API server returned error (HTTP " + statusCode + ").");
        } else if (statusCode != 200) {
            throw new GeminiException("network", "Gemini API request failed with status HTTP " + statusCode);
        }

        return parseGeminiResponse(responseBody);
    }

    /**
     * Builds the JSON request payload for generateContent with structured responseSchema.
     */
    public String buildRequestBody(String base64Data, String mimeType, String userSpecies, String userSymptom) {
        JsonObject root = new JsonObject();

        JsonArray contents = new JsonArray();
        JsonObject contentObj = new JsonObject();
        JsonArray parts = new JsonArray();

        // 1. Prompt instructions
        JsonObject textPart = new JsonObject();
        textPart.addProperty("text", buildPrompt(userSpecies, userSymptom));
        parts.add(textPart);

        // 2. Multimodal image inline_data
        JsonObject imagePart = new JsonObject();
        JsonObject inlineData = new JsonObject();
        inlineData.addProperty("mime_type", mimeType);
        inlineData.addProperty("data", base64Data);
        imagePart.add("inline_data", inlineData);
        parts.add(imagePart);

        contentObj.add("parts", parts);
        contents.add(contentObj);
        root.add("contents", contents);

        // 3. generationConfig requesting structured JSON matching responseSchema
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("responseMimeType", "application/json");
        generationConfig.add("responseSchema", buildResponseSchema());
        root.add("generationConfig", generationConfig);

        return gson.toJson(root);
    }

    /**
     * Builds the Gemini responseSchema defining all required bilingual fields.
     */
    public static JsonObject buildResponseSchema() {
        JsonObject schema = new JsonObject();
        schema.addProperty("type", "OBJECT");

        JsonObject properties = new JsonObject();

        addStringProperty(properties, "problemEn", "Most likely plant problem, disease name, or 'Healthy' in English");
        addStringProperty(properties, "problemUr", "Most likely plant problem, disease name, or 'صحت مند پودا' in Urdu script");
        addStringProperty(properties, "explanationEn", "Detailed botanical diagnostic explanation in English");
        addStringProperty(properties, "explanationUr", "Detailed botanical diagnostic explanation in authentic Urdu script");
        addStringProperty(properties, "detectedSpecies", "Botanical or common name of the identified plant species, or 'Unknown' / 'Non-plant object'");
        addStringProperty(properties, "confidence", "Diagnostic confidence level ('low', 'medium', or 'high')");
        addStringProperty(properties, "confidenceNoteEn", "Friendly note explaining the AI diagnostic basis and reminding user it is an estimate in English");
        addStringProperty(properties, "confidenceNoteUr", "Friendly note explaining the AI diagnostic basis and reminding user it is an estimate in Urdu");

        addArrayProperty(properties, "causesEn", "List of probable causes in English");
        addArrayProperty(properties, "causesUr", "List of probable causes in Urdu script");
        addArrayProperty(properties, "symptomsEn", "List of observable foliar symptoms in English");
        addArrayProperty(properties, "symptomsUr", "List of observable foliar symptoms in Urdu script");
        addArrayProperty(properties, "remediesEn", "Step-by-step organic remedies and cultural treatments in English");
        addArrayProperty(properties, "remediesUr", "Step-by-step organic remedies and cultural treatments in Urdu script");
        addArrayProperty(properties, "medicinesEn", "Safe botanical protection products (e.g. cold-pressed neem oil) in English");
        addArrayProperty(properties, "medicinesUr", "Safe botanical protection products in Urdu script");
        addArrayProperty(properties, "warningsEn", "Care warnings and precautions in English");
        addArrayProperty(properties, "warningsUr", "Care warnings and precautions in Urdu script");
        addArrayProperty(properties, "preventionEn", "Long-term preventive cultural practices in English");
        addArrayProperty(properties, "preventionUr", "Long-term preventive cultural practices in Urdu script");

        schema.add("properties", properties);

        JsonArray required = new JsonArray();
        required.add("problemEn");
        required.add("problemUr");
        required.add("explanationEn");
        required.add("explanationUr");
        required.add("detectedSpecies");
        required.add("causesEn");
        required.add("causesUr");
        required.add("symptomsEn");
        required.add("symptomsUr");
        required.add("remediesEn");
        required.add("remediesUr");
        required.add("medicinesEn");
        required.add("medicinesUr");
        required.add("warningsEn");
        required.add("warningsUr");
        required.add("preventionEn");
        required.add("preventionUr");
        required.add("confidenceNoteEn");
        required.add("confidenceNoteUr");

        schema.add("required", required);
        return schema;
    }

    private static void addStringProperty(JsonObject properties, String name, String description) {
        JsonObject prop = new JsonObject();
        prop.addProperty("type", "STRING");
        prop.addProperty("description", description);
        properties.add(name, prop);
    }

    private static void addArrayProperty(JsonObject properties, String name, String description) {
        JsonObject prop = new JsonObject();
        prop.addProperty("type", "ARRAY");
        prop.addProperty("description", description);
        JsonObject items = new JsonObject();
        items.addProperty("type", "STRING");
        prop.add("items", items);
        properties.add(name, prop);
    }

    /**
     * Builds the prompt instructing Gemini to act as a certified plant pathologist
     * with bilingual outputs, organic recommendations, and non-plant handling.
     */
    private static String buildPrompt(String userSpecies, String userSymptom) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are an expert botanical plant pathologist and master horticulturist.\n")
          .append("Carefully analyze the provided image:\n")
          .append("1. SPECIES IDENTIFICATION: Identify the plant species (common name and scientific name) if visible. If unrecognizable, state 'Unknown'.\n")
          .append("2. NON-PLANT & BLURRY DETECTION: If the photo is clearly NOT a plant (e.g. human face, animal, room furniture, electronic gadget, animal, non-plant item) or is too blurry/dark to see botanical tissues, set problemEn to 'Not a Plant / Image Unclear' and problemUr to 'پودا نہیں ہے / تصویر واضح نہیں ہے', explain what is seen in explanationEn and explanationUr, set detectedSpecies to 'Non-plant object', and guide the user to provide a clear photo of plant foliage or stems.\n")
          .append("3. PATHOLOGY / HEALTH: If it is a plant, evaluate whether it is 'Healthy' (problemUr: 'صحت مند پودا') or diagnose the most likely foliar issue (e.g. Chlorosis/Yellowing Leaves, Fungal Leaf Spot, Powdery Mildew, Root Rot, Pest Infestation, Underwatering, Sunburn, Nutrient Deficiency).\n")
          .append("4. CONFIDENCE: Set confidence to 'low', 'medium', or 'high'.\n")
          .append("5. BILINGUAL URDU & ENGLISH: You MUST return all fields in BOTH English and authentic, grammatically correct Urdu written in authentic Urdu script (نستعلیق / عربی رسم الخط). Do NOT use Roman Urdu.\n")
          .append("6. ORGANIC ONLY: Strongly recommend safe, organic remedies (e.g. cold-pressed neem oil spray, gentle insecticidal soap, improving drainage, regulating watering rhythm, sterilized pruning). Avoid recommending dangerous or toxic synthetic chemical pesticides.\n")
          .append("7. DISCLAIMER: State clearly in confidenceNoteEn and confidenceNoteUr that this diagnosis is an AI estimate and not an agricultural laboratory certification.\n");

        if (userSpecies != null && !userSpecies.trim().isEmpty() && !userSpecies.equalsIgnoreCase("Auto-detect")) {
            sb.append("\nUser indicated plant species: ").append(userSpecies.trim()).append(". Please verify if the photo matches this species.\n");
        }
        if (userSymptom != null && !userSymptom.trim().isEmpty()) {
            sb.append("User indicated symptom: ").append(userSymptom.trim()).append(".\n");
        }

        return sb.toString();
    }

    /**
     * Parses the Gemini API response (or the inner structured JSON) into a DiagnosisResult.
     * Accessible for testing with mock responses.
     */
    public static DiagnosisResult parseGeminiResponse(String jsonString) throws GeminiException {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            throw new GeminiException("invalid_response", "Empty response payload from Gemini.");
        }

        try {
            JsonElement rootElem = JsonParser.parseString(jsonString);
            if (!rootElem.isJsonObject()) {
                throw new GeminiException("invalid_response", "Response is not a valid JSON object.");
            }
            JsonObject root = rootElem.getAsJsonObject();

            // If the JSON is the full Gemini API wrapper:
            JsonObject payloadObj = root;
            if (root.has("candidates")) {
                JsonArray candidates = root.getAsJsonArray("candidates");
                if (candidates == null || candidates.isEmpty()) {
                    throw new GeminiException("safety_block", "Gemini returned empty candidates list (possibly blocked by safety filters).");
                }
                JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                if (firstCandidate.has("finishReason")) {
                    String finishReason = firstCandidate.get("finishReason").getAsString();
                    if ("SAFETY".equalsIgnoreCase(finishReason) || "RECITATION".equalsIgnoreCase(finishReason) || "BLOCKLIST".equalsIgnoreCase(finishReason)) {
                        throw new GeminiException("safety_block", "Gemini response blocked due to finishReason: " + finishReason);
                    }
                }
                if (!firstCandidate.has("content")) {
                    throw new GeminiException("safety_block", "Gemini candidate does not contain content.");
                }
                JsonObject content = firstCandidate.getAsJsonObject("content");
                JsonArray parts = content.getAsJsonArray("parts");
                if (parts == null || parts.isEmpty()) {
                    throw new GeminiException("invalid_response", "Gemini response contains no parts.");
                }
                String text = parts.get(0).getAsJsonObject().get("text").getAsString();
                payloadObj = JsonParser.parseString(text).getAsJsonObject();
            }

            // Extract fields from structured JSON payload
            String problemEn = getString(payloadObj, "problemEn", "Botanical Assessment");
            String problemUr = getString(payloadObj, "problemUr", "پودے کی تشخیص");
            String explanationEn = getString(payloadObj, "explanationEn", "Analysis completed.");
            String explanationUr = getString(payloadObj, "explanationUr", "تجزیہ مکمل ہو گیا۔");

            List<String> causesEn = getStringList(payloadObj, "causesEn");
            List<String> causesUr = getStringList(payloadObj, "causesUr");
            List<String> symptomsEn = getStringList(payloadObj, "symptomsEn");
            List<String> symptomsUr = getStringList(payloadObj, "symptomsUr");
            List<String> remediesEn = getStringList(payloadObj, "remediesEn");
            List<String> remediesUr = getStringList(payloadObj, "remediesUr");
            List<String> medicinesEn = getStringList(payloadObj, "medicinesEn");
            List<String> medicinesUr = getStringList(payloadObj, "medicinesUr");
            List<String> warningsEn = getStringList(payloadObj, "warningsEn");
            List<String> warningsUr = getStringList(payloadObj, "warningsUr");
            List<String> preventionEn = getStringList(payloadObj, "preventionEn");
            List<String> preventionUr = getStringList(payloadObj, "preventionUr");

            String confidenceNoteEn = getString(payloadObj, "confidenceNoteEn", "AI-powered botanical estimate.");
            String confidenceNoteUr = getString(payloadObj, "confidenceNoteUr", "مصنوعی ذہانت کی بنیاد پر تجزیہ۔");
            String detectedSpecies = getString(payloadObj, "detectedSpecies", "Unknown");
            String confidence = getString(payloadObj, "confidence", "medium");

            DiagnosisResult result = new DiagnosisResult(
                problemEn, problemUr,
                explanationEn, explanationUr,
                causesEn, causesUr,
                symptomsEn, symptomsUr,
                remediesEn, remediesUr,
                medicinesEn, medicinesUr,
                warningsEn, warningsUr,
                preventionEn, preventionUr,
                confidenceNoteEn, confidenceNoteUr
            );
            result.setDetectedSpecies(detectedSpecies);
            result.setConfidence(confidence);
            result.setSource("gemini");
            return result;

        } catch (JsonSyntaxException e) {
            throw new GeminiException("invalid_response", "Failed to parse structured JSON from Gemini: " + e.getMessage(), e);
        } catch (Exception e) {
            if (e instanceof GeminiException) throw (GeminiException) e;
            throw new GeminiException("invalid_response", "Error processing Gemini diagnosis payload: " + e.getMessage(), e);
        }
    }

    public static String cleanBase64(String input) {
        if (input == null) return "";
        int commaIndex = input.indexOf(',');
        if (commaIndex != -1 && input.substring(0, commaIndex).contains("base64")) {
            return input.substring(commaIndex + 1).trim();
        }
        return input.trim();
    }

    private static String getString(JsonObject obj, String key, String defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString();
        }
        return defaultValue;
    }

    private static List<String> getStringList(JsonObject obj, String key) {
        List<String> list = new ArrayList<>();
        if (obj.has(key) && obj.get(key).isJsonArray()) {
            JsonArray arr = obj.getAsJsonArray(key);
            for (JsonElement e : arr) {
                if (e != null && !e.isJsonNull()) {
                    list.add(e.getAsString());
                }
            }
        }
        return list;
    }
}
