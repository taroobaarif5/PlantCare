package com.plantcare.server;

import com.google.gson.*;
import com.plantcare.config.Theme;
import com.plantcare.db.*;
import com.plantcare.model.*;
import com.plantcare.service.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * Embedded HTTP REST API Server for PlantCare.
 * Provides endpoints for Authentication, Scans, Plant Profiles,
 * Growth Tracking, and Activity Logs, backed by SQLite.
 */
public class ApiServer {

    private static final int PORT = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

    private final AuthService authService;
    private final ActivityService activityService;
    private final DiagnosticEngine diagnosticEngine;
    private static final String PLANTCARE_AI_URL = System.getenv().getOrDefault("PLANTCARE_AI_URL", "http://127.0.0.1:8000");
    private static final java.net.http.HttpClient HTTP = java.net.http.HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(5)).build();
    private final GeminiService geminiService;
    private final PlantDao plantDao;
    private final ScanDao scanDao;
    private final GrowthDao growthDao;
    private final ActivityDao activityDao;
    private final Gson gson;

    private record Session(int userId, long expiresAt) {}
    private final java.util.concurrent.ConcurrentHashMap<String, Session> sessions = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.security.SecureRandom random = new java.security.SecureRandom();

    private String issueToken(int userId) {
        long now = System.currentTimeMillis();
        sessions.entrySet().removeIf(e -> e.getValue().expiresAt() <= now);
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.put(token, new Session(userId, now + 86400000L));
        return token;
    }

    private String bearer(HttpExchange exchange) {
        String header = exchange.getRequestHeaders().getFirst("Authorization");
        return header != null && header.startsWith("Bearer ") ? header.substring(7) : "";
    }

    private int authenticatedUser(HttpExchange exchange) throws IOException {
        String token = bearer(exchange);
        Session session = sessions.get(token);
        if (session == null || session.expiresAt() <= System.currentTimeMillis()) {
            sessions.remove(token);
            sendResponse(exchange, 401, "{\"error\":\"Please sign in again\"}");
            return -1;
        }
        return session.userId();
    }

    private HttpServer server;

    public ApiServer() {
        this.authService = new AuthService();
        this.activityService = new ActivityService();
        this.diagnosticEngine = new DiagnosticEngine();
        this.geminiService = new GeminiService();
        this.plantDao = new PlantDao();
        this.scanDao = new ScanDao();
        this.growthDao = new GrowthDao();
        this.activityDao = new ActivityDao();
        this.gson = new Gson();
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/health", exchange -> {
            if (!"GET".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            try (var connection = DatabaseManager.getConnection(); var statement = connection.createStatement(); var result = statement.executeQuery("SELECT 1")) {
                sendResponse(exchange, result.next() ? 200 : 503, "{\"service\":\"plantcare\",\"database\":\"reachable\"}");
            } catch (SQLException e) {
                sendResponse(exchange, 503, "{\"error\":\"Database unavailable\"}");
            }
        });
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/logout", exchange -> {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendCors(exchange);
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            sessions.remove(bearer(exchange));
            sendResponse(exchange, 200, "{\"success\":true}");
        });
        server.createContext("/api/stats", new StatsHandler());
        server.createContext("/api/profiles", new ProfilesHandler());
        server.createContext("/api/scan", new ScanHandler());
        server.createContext("/api/scans", new ScanHistoryHandler());
        server.createContext("/api/plants", new PlantsHandler());
        server.createContext("/api/growth", new GrowthHandler());
        server.createContext("/api/activities", new ActivitiesHandler());
        server.createContext("/api/troubleshoot", new TroubleshootHandler());

        server.setExecutor(null); // Default single/worker thread executor
        server.start();
        System.out.println("🌿 PlantCare Java REST Server active at: http://localhost:" + PORT);
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    // --- CORS Helper ---
    private static void sendCors(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String responseJson) throws IOException {
        sendCors(exchange);
        byte[] bytes = responseJson.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody();
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int read;
            long totalRead = 0;
            final long MAX_BODY_BYTES = 10 * 1024 * 1024; // 10 MB maximum safeguard
            while ((read = is.read(buf)) != -1) {
                totalRead += read;
                if (totalRead > MAX_BODY_BYTES) {
                    throw new IOException("Request payload exceeds maximum allowed size of 10 MB.");
                }
                bos.write(buf, 0, read);
            }
            return bos.toString(StandardCharsets.UTF_8);
        }
    }

    private static Map<String, String> parseQueryParams(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isEmpty()) return map;
        for (String param : query.split("&")) {
            String[] pair = param.split("=");
            if (pair.length > 1) {
                map.put(pair[0], java.net.URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
            } else if (pair.length == 1) {
                map.put(pair[0], "");
            }
        }
        return map;
    }

    // Simple JSON value extractor
    private static String getJsonField(String json, String field) {
        String pattern = "\"" + field + "\"\\s*:\\s*";
        int idx = json.indexOf("\"" + field + "\"");
        if (idx == -1) return null;
        int colon = json.indexOf(":", idx);
        if (colon == -1) return null;
        String rest = json.substring(colon + 1).trim();
        if (rest.startsWith("\"")) {
            int endQuote = rest.indexOf("\"", 1);
            if (endQuote != -1) {
                return rest.substring(1, endQuote);
            }
        } else {
            // number or boolean
            int end = 0;
            while (end < rest.length() && (Character.isLetterOrDigit(rest.charAt(end)) || rest.charAt(end) == '.' || rest.charAt(end) == '-')) {
                end++;
            }
            return rest.substring(0, end);
        }
        return null;
    }

    // --- Handlers ---

    private class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            String body = readBody(exchange);
            String name = getJsonField(body, "fullName");
            String email = getJsonField(body, "email");
            String password = getJsonField(body, "password");
            String confirm = getJsonField(body, "confirmPassword");

            try {
                User user = authService.register(name, email, password, confirm);
                sendResponse(exchange, 200, String.format(
                    "{\"success\":true,\"token\":\"%s\",\"user\":{\"id\":%d,\"fullName\":\"%s\",\"email\":\"%s\"}}",
                    issueToken(user.getId()), user.getId(), escape(user.getFullName()), escape(user.getEmail())
                ));
            } catch (Exception e) {
                sendResponse(exchange, 400, "{\"success\":false,\"error\":\"" + escape(e.getMessage()) + "\"}");
            }
        }
    }

    private class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            String body = readBody(exchange);
            String email = getJsonField(body, "email");
            String password = getJsonField(body, "password");

            try {
                User user = authService.login(email, password);
                sendResponse(exchange, 200, String.format(
                    "{\"success\":true,\"token\":\"%s\",\"user\":{\"id\":%d,\"fullName\":\"%s\",\"email\":\"%s\"}}",
                    issueToken(user.getId()), user.getId(), escape(user.getFullName()), escape(user.getEmail())
                ));
            } catch (Exception e) {
                sendResponse(exchange, 401, "{\"success\":false,\"error\":\"" + escape(e.getMessage()) + "\"}");
            }
        }
    }

    private class StatsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            int userId = authenticatedUser(exchange);
            if (userId < 0) return;

            Map<String, Integer> stats = activityService.getUserStatistics(userId);
            String json = String.format(
                "{\"totalScans\":%d,\"myPlants\":%d,\"growthLogs\":%d,\"totalActivities\":%d}",
                stats.getOrDefault("totalScans", 0),
                stats.getOrDefault("myPlants", 0),
                stats.getOrDefault("growthLogs", 0),
                stats.getOrDefault("totalActivities", 0)
            );
            sendResponse(exchange, 200, json);
        }
    }

    private class ProfilesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            List<PlantProfile> list = BotanicalKnowledgeBase.getAllPlantProfiles();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                PlantProfile p = list.get(i);
                if (i > 0) sb.append(",");
                sb.append(String.format(
                    "{\"speciesId\":\"%s\",\"commonName\":\"%s\",\"scientificName\":\"%s\",\"category\":\"%s\"," +
                    "\"sunlightHours\":%d,\"lightType\":\"%s\",\"wateringIntervalDays\":%d,\"wateringGuide\":\"%s\"," +
                    "\"soilMoisture\":\"%s\",\"minTempC\":%d,\"maxTempC\":%d,\"humidityPercent\":%d,\"careDifficulty\":\"%s\",\"description\":\"%s\"}",
                    p.getSpeciesId(), escape(p.getCommonName()), escape(p.getScientificName()), escape(p.getCategory()),
                    p.getSunlightHours(), escape(p.getLightType()), p.getWateringIntervalDays(), escape(p.getWateringGuide()),
                    escape(p.getSoilMoisture()), p.getMinTempC(), p.getMaxTempC(), p.getHumidityPercent(), escape(p.getCareDifficulty()), escape(p.getDescription())
                ));
            }
            sb.append("]");
            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class ScanHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }

            String body;
            try {
                body = readBody(exchange);
            } catch (IOException e) {
                sendResponse(exchange, 413, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
                return;
            }

            JsonObject reqObj;
            try {
                reqObj = JsonParser.parseString(body).getAsJsonObject();
            } catch (Exception e) {
                sendResponse(exchange, 400, "{\"error\":\"Malformed JSON request body\"}");
                return;
            }

            int userId = authenticatedUser(exchange);
            if (userId < 0) return;
            String species = reqObj.has("plantSpecies") && !reqObj.get("plantSpecies").isJsonNull() ? reqObj.get("plantSpecies").getAsString() : null;
            String symptomStr = reqObj.has("symptom") && !reqObj.get("symptom").isJsonNull() ? reqObj.get("symptom").getAsString() : null;
            String imageBase64 = reqObj.has("imageBase64") && !reqObj.get("imageBase64").isJsonNull() ? reqObj.get("imageBase64").getAsString() : null;
            String mimeType = reqObj.has("mimeType") && !reqObj.get("mimeType").isJsonNull() ? reqObj.get("mimeType").getAsString() : "image/jpeg";

            // If image was passed as Data URL, extract mimeType if embedded
            if (imageBase64 != null && imageBase64.startsWith("data:")) {
                int semicolon = imageBase64.indexOf(';');
                if (semicolon > 5) {
                    mimeType = imageBase64.substring(5, semicolon).toLowerCase();
                }
            }

            String cleanedImage = GeminiService.cleanBase64(imageBase64);

            // Validation: Image format & decoded size (~5 MB max)
            if (!cleanedImage.isEmpty()) {
                if (mimeType == null || (!mimeType.equalsIgnoreCase("image/jpeg") && !mimeType.equalsIgnoreCase("image/jpg") && !mimeType.equalsIgnoreCase("image/png") && !mimeType.equalsIgnoreCase("image/webp"))) {
                    sendResponse(exchange, 400, "{\"error\":\"Unsupported image format. Allowed formats: image/jpeg, image/png, image/webp.\"}");
                    return;
                }
                long estimatedDecodedSize = (long) cleanedImage.length() * 3 / 4;
                if (estimatedDecodedSize > 5 * 1024 * 1024) {
                    sendResponse(exchange, 400, "{\"error\":\"Image size exceeds maximum limit of 5 MB.\"}");
                    return;
                }
            }

            if (cleanedImage.isEmpty()) {
                sendResponse(exchange, 400, "{\"error\":\"No image provided. Please capture or upload a photo of a plant or flower.\"}");
                return;
            }

            if ("gemini".equalsIgnoreCase(System.getenv("PLANTCARE_AI_ENGINE"))) {
                try {
                    DiagnosisResult result = geminiService.diagnose(cleanedImage, mimeType, species, symptomStr);
                    JsonObject out = gson.toJsonTree(result).getAsJsonObject();
                    String name = Objects.toString(result.getDetectedSpecies(), "Unknown");
                    String problem = Objects.toString(result.getProblemEn(), "");
                    String lower = problem.toLowerCase(Locale.ROOT);
                    boolean unsupported = lower.contains("not a plant") || lower.contains("image unclear") || name.equalsIgnoreCase("Non-plant object");
                    boolean healthy = problem.equalsIgnoreCase("Healthy");
                    out.addProperty("plantNameEn", name);
                    out.addProperty("plantNameUr", "");
                    out.addProperty("category", unsupported ? "Unsupported / Non-plant" : "Unidentified");
                    out.addProperty("speciesConfidence", 0);
                    out.add("alternatives", new JsonArray());
                    out.addProperty("healthStatus", unsupported ? "unsupported" : healthy ? "healthy" : "uncertain");
                    out.addProperty("diagnosisType", "visual_estimate");
                    out.addProperty("diseaseNameEn", problem);
                    out.addProperty("diseaseNameUr", result.getProblemUr());
                    out.addProperty("confidenceLevel", "low");
                    out.addProperty("confidence", 0);
                    out.addProperty("confidenceNoteEn", "Gemini visual estimate; no calibrated confidence score. " + Objects.toString(result.getConfidenceNoteEn(), ""));
                    out.addProperty("confidenceNoteUr", "یہ بصری اندازہ ہے، تصدیق شدہ اعتماد کا اسکور نہیں۔ " + Objects.toString(result.getConfidenceNoteUr(), ""));
                    for (String lang : List.of("En", "Ur")) {
                        JsonElement remedies = out.get("remedies" + lang);
                        out.add("treatment" + lang, remedies == null ? new JsonArray() : remedies.deepCopy());
                        out.add("homeRemedies" + lang, remedies == null ? new JsonArray() : remedies.deepCopy());
                    }
                    JsonObject care = new JsonObject();
                    for (String key : List.of("watering", "sunlight", "general")) {
                        care.addProperty(key + "En", "Species-specific care not verified.");
                        care.addProperty(key + "Ur", "پودے کی مخصوص دیکھ بھال کی تصدیق نہیں ہوئی۔");
                    }
                    out.add("care", care);
                    out.addProperty("modelEngine", "Google Gemini visual estimate");
                    if (!unsupported) diagnosticEngine.saveDiagnosisToHistory(userId, name, "", result);
                    sendResponse(exchange, 200, gson.toJson(out));
                } catch (Exception e) {
                    sendResponse(exchange, 503, "{\"error\":\"Cloud diagnosis unavailable. Please try again later.\"}");
                }
                return;
            }

            // Real AI diagnosis is delegated to the local PlantCare-API (Python/FastAPI: PlantVillage MobileNetV2 + CLIP).
            String aiJson;
            try {
                JsonObject forward = new JsonObject();
                forward.addProperty("imageBase64", cleanedImage);
                forward.addProperty("mimeType", mimeType);
                if (species != null && !species.isBlank()) forward.addProperty("plantSpecies", species);
                java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder(java.net.URI.create(PLANTCARE_AI_URL + "/api/scan"))
                        .timeout(java.time.Duration.ofSeconds(120))
                        .header("Content-Type", "application/json")
                        .POST(java.net.http.HttpRequest.BodyPublishers.ofString(forward.toString(), StandardCharsets.UTF_8))
                        .build();
                java.net.http.HttpResponse<String> aiRes = HTTP.send(req, java.net.http.HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                if (aiRes.statusCode() != 200) {
                    String detail = "AI service returned HTTP " + aiRes.statusCode();
                    try { detail = JsonParser.parseString(aiRes.body()).getAsJsonObject().get("detail").getAsString(); } catch (Exception ignored) {}
                    sendResponse(exchange, aiRes.statusCode() == 400 ? 400 : 502, "{\"error\":\"" + escape(detail) + "\"}");
                    return;
                }
                aiJson = aiRes.body();
            } catch (Exception e) {
                System.err.println("[PlantCare AI] Could not reach " + PLANTCARE_AI_URL + ": " + e);
                sendResponse(exchange, 503, "{\"error\":\"PlantCare AI service is not running at " + PLANTCARE_AI_URL
                        + ". Start it with PlantCare-API\\\\start_api.bat and try again.\"}");
                return;
            }

            // Save diagnosis to history (scan table schema unchanged)
            try {
                DiagnosisResult result = gson.fromJson(aiJson, DiagnosisResult.class);
                JsonObject ai = JsonParser.parseString(aiJson).getAsJsonObject();
                String status = ai.has("healthStatus") ? ai.get("healthStatus").getAsString() : "";
                if (!"unsupported".equals(status)) {
                    String speciesToSave = ai.has("plantNameEn") ? ai.get("plantNameEn").getAsString() : (species != null ? species : "General Plant");
                    diagnosticEngine.saveDiagnosisToHistory(userId, speciesToSave, "", result);
                }
            } catch (Exception e) {
                System.err.println("[PlantCare] Could not save scan history: " + e);
            }

            sendResponse(exchange, 200, aiJson);
        }
    }

    private class ScanHistoryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            int userId = authenticatedUser(exchange);
            if (userId < 0) return;

            List<ScanRecord> list = scanDao.getScansForUser(userId);
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                ScanRecord r = list.get(i);
                if (i > 0) sb.append(",");
                sb.append(String.format(
                    "{\"id\":%d,\"plantSpecies\":\"%s\",\"problemEn\":\"%s\",\"problemUr\":\"%s\",\"diagnosisEn\":\"%s\",\"diagnosisUr\":\"%s\"," +
                    "\"remedyEn\":\"%s\",\"remedyUr\":\"%s\",\"scannedAt\":\"%s\"}",
                    r.getId(), escape(r.getPlantSpecies()), escape(r.getProblemEn()), escape(r.getProblemUr()),
                    escape(r.getDiagnosisEn()), escape(r.getDiagnosisUr()), escape(r.getRemedyEn()), escape(r.getRemedyUr()),
                    r.getScannedAt() != null ? DATE_FORMAT.format(r.getScannedAt()) : ""
                ));
            }
            sb.append("]");
            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class PlantsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                int userId = authenticatedUser(exchange);
            if (userId < 0) return;
                String plantName = getJsonField(body, "plantName");
                String speciesId = getJsonField(body, "speciesId");
                String scientificName = getJsonField(body, "scientificName");
                String notes = getJsonField(body, "notes");

                Plant plant = new Plant();
                plant.setUserId(userId);
                plant.setPlantName(plantName);
                plant.setSpeciesId(speciesId != null ? speciesId : "monstera");
                plant.setScientificName(scientificName != null ? scientificName : "");
                plant.setNotes(notes != null ? notes : "");

                try {
                    Plant saved = plantDao.addPlant(plant);
                    activityDao.log(userId, "PLANT_ADDED", "Added plant: " + plantName);
                    sendResponse(exchange, 200, "{\"success\":true,\"id\":" + saved.getId() + "}");
                } catch (SQLException e) {
                    sendResponse(exchange, 500, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
                }
            } else {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int userId = authenticatedUser(exchange);
            if (userId < 0) return;
                List<Plant> list = plantDao.getPlantsForUser(userId);
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    Plant p = list.get(i);
                    if (i > 0) sb.append(",");
                    sb.append(String.format(
                        "{\"id\":%d,\"plantName\":\"%s\",\"scientificName\":\"%s\",\"speciesId\":\"%s\",\"notes\":\"%s\"}",
                        p.getId(), escape(p.getPlantName()), escape(p.getScientificName()), escape(p.getSpeciesId()), escape(p.getNotes())
                    ));
                }
                sb.append("]");
                sendResponse(exchange, 200, sb.toString());
            }
        }
    }

    private class GrowthHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                String body = readBody(exchange);
                int userId = authenticatedUser(exchange);
            if (userId < 0) return;
                int plantId = parseInt(getJsonField(body, "plantId"), 1);
                double height = Double.parseDouble(getJsonField(body, "heightCm"));
                String status = getJsonField(body, "healthStatus");
                String notes = getJsonField(body, "notes");

                GrowthRecord r = new GrowthRecord();
                r.setUserId(userId);
                r.setPlantId(plantId);
                r.setHeightCm(height);
                r.setHealthStatus(status != null ? status : "Healthy");
                r.setNotes(notes != null ? notes : "");

                try {
                    GrowthRecord saved = growthDao.addGrowthRecord(r);
                    activityDao.log(userId, "GROWTH_LOGGED", "Recorded " + height + " cm height measurement");
                    sendResponse(exchange, 200, "{\"success\":true,\"id\":" + saved.getId() + "}");
                } catch (SQLException e) {
                    sendResponse(exchange, 500, "{\"error\":\"" + escape(e.getMessage()) + "\"}");
                }
            } else if ("DELETE".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int recordId = parseInt(query.get("id"), 0);
                int userId = authenticatedUser(exchange);
            if (userId < 0) return;
                boolean ok = growthDao.deleteGrowthRecord(recordId, userId);
                sendResponse(exchange, 200, "{\"success\":" + ok + "}");
            } else {
                Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
                int plantId = parseInt(query.get("plantId"), 0);
                int userId = authenticatedUser(exchange);
            if (userId < 0) return;

                List<GrowthRecord> list = (plantId > 0)
                    ? growthDao.getGrowthRecordsForPlant(plantId, userId)
                    : growthDao.getAllGrowthRecordsForUser(userId);

                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < list.size(); i++) {
                    GrowthRecord r = list.get(i);
                    if (i > 0) sb.append(",");
                    sb.append(String.format(
                        "{\"id\":%d,\"plantId\":%d,\"plantName\":\"%s\",\"heightCm\":%.2f,\"healthStatus\":\"%s\",\"notes\":\"%s\",\"recordedAt\":\"%s\"}",
                        r.getId(), r.getPlantId(), escape(r.getPlantName() != null ? r.getPlantName() : ""), r.getHeightCm(),
                        escape(r.getHealthStatus()), escape(r.getNotes()),
                        r.getRecordedAt() != null ? DATE_FORMAT.format(r.getRecordedAt()) : ""
                    ));
                }
                sb.append("]");
                sendResponse(exchange, 200, sb.toString());
            }
        }
    }

    private class ActivitiesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            Map<String, String> query = parseQueryParams(exchange.getRequestURI().getQuery());
            int userId = authenticatedUser(exchange);
            if (userId < 0) return;

            List<ActivityLog> list = activityService.getRecentActivities(userId, 20);
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                ActivityLog a = list.get(i);
                if (i > 0) sb.append(",");
                sb.append(String.format(
                    "{\"id\":%d,\"activityType\":\"%s\",\"description\":\"%s\",\"timestamp\":\"%s\"}",
                    a.getId(), escape(a.getActivityType()), escape(a.getDescription()),
                    a.getTimestamp() != null ? DATE_FORMAT.format(a.getTimestamp()) : ""
                ));
            }
            sb.append("]");
            sendResponse(exchange, 200, sb.toString());
        }
    }

    private class TroubleshootHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            sendCors(exchange);
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }
            List<TroubleShootItem> list = BotanicalKnowledgeBase.getAllTroubleshootItems();
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                TroubleShootItem t = list.get(i);
                if (i > 0) sb.append(",");
                sb.append(String.format(
                    "{\"id\":\"%s\",\"titleEn\":\"%s\",\"titleUr\":\"%s\",\"category\":\"%s\",\"summaryEn\":\"%s\",\"summaryUr\":\"%s\"," +
                    "\"causesEn\":%s,\"causesUr\":%s,\"remediesEn\":%s,\"remediesUr\":%s,\"preventionEn\":%s,\"preventionUr\":%s}",
                    t.getId(), escape(t.getTitleEn()), escape(t.getTitleUr()), escape(t.getCategory()),
                    escape(t.getSummaryEn()), escape(t.getSummaryUr()),
                    toJsonArray(t.getCausesEn()), toJsonArray(t.getCausesUr()),
                    toJsonArray(t.getRemediesEn()), toJsonArray(t.getRemediesUr()),
                    toJsonArray(t.getPreventionEn()), toJsonArray(t.getPreventionUr())
                ));
            }
            sb.append("]");
            sendResponse(exchange, 200, sb.toString());
        }
    }

    private static String toJsonArray(List<String> list) {
        if (list == null) return "[]";
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escape(list.get(i))).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\b", "\\b")
                .replace("\f", "\\f")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static int parseInt(String s, int dflt) {
        if (s == null) return dflt;
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return dflt;
        }
    }

    public static void main(String[] args) throws IOException {
        DatabaseManager.initializeDatabase();
        ApiServer server = new ApiServer();
        server.start();
    }
}
