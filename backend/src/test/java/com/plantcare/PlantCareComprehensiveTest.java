package com.plantcare;

import com.google.gson.*;
import com.plantcare.db.*;
import com.plantcare.model.*;
import com.plantcare.service.*;
import java.io.File;
import java.sql.Connection;
import java.sql.Statement;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * PlantCareComprehensiveTest validates all critical functional requirements:
 * 1. Database schema creation & tables
 * 2. User registration, PBKDF2 hashing, duplicate checks
 * 3. Authentication & session isolation between distinct users
 * 4. Transparent botanical diagnostic engine & bilingual outputs (English & Urdu)
 * 5. Species-specific care graph profiles (Sunlight, Water, Temp, Humidity)
 * 6. Daily usage activity logging & search
 * 7. Growth tracking & height measurements persistence
 */
public class PlantCareComprehensiveTest {

    private static int testsPassed = 0;
    private static int testsTotal = 0;

    public static void main(String[] args) {
        System.out.println("=================================================================");
        System.out.println("🌿 PLANTCARE COMPREHENSIVE AUTOMATED TEST SUITE 🌿");
        System.out.println("=================================================================\n");

        runTest("Database Initialization", PlantCareComprehensiveTest::testDatabaseInit);
        runTest("PBKDF2 Password Hashing & Security", PlantCareComprehensiveTest::testSecurityAndAuth);
        runTest("Duplicate Email Prevention & Validation", PlantCareComprehensiveTest::testValidation);
        runTest("User Data Isolation (Strict Privacy)", PlantCareComprehensiveTest::testUserIsolation);
        runTest("Botanical Knowledge Base & Care Profiles", PlantCareComprehensiveTest::testPlantProfiles);
        runTest("Transparent Diagnostic Engine & Bilingual Output", PlantCareComprehensiveTest::testDiagnosticEngineBilingual);
        runTest("Diagnostic Engine Healthy Foliage & Ratio Logic", PlantCareComprehensiveTest::testHealthyDiagnosisLogic);
        runTest("Gemini Service Fallback When Key Missing", PlantCareComprehensiveTest::testGeminiServiceFallbackWhenNoApiKey);
        runTest("Gemini Vision Structured JSON Response Parsing", PlantCareComprehensiveTest::testGeminiResponseParsing);
        runTest("Gemini Vision Non-Plant Photo Rejection Parsing", PlantCareComprehensiveTest::testNonPlantDetectionParsing);
        runTest("Daily Usage Activity Logging & Persistence", PlantCareComprehensiveTest::testActivityLogging);
        runTest("Growth Tracking & Trend Calculation", PlantCareComprehensiveTest::testGrowthTracking);

        System.out.println("\n=================================================================");
        System.out.println(String.format("🏁 TEST SUMMARY: %d / %d TESTS PASSED SUCCESSFULLY!", testsPassed, testsTotal));
        System.out.println("=================================================================");

        if (testsPassed != testsTotal) {
            System.exit(1);
        }
    }

    private static void runTest(String name, Runnable test) {
        testsTotal++;
        System.out.print("▶ Testing " + name + "... ");
        try {
            test.run();
            testsPassed++;
            System.out.println("PASSED ✓");
        } catch (Throwable t) {
            System.out.println("FAILED ✗: " + t.getMessage());
            t.printStackTrace();
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null && actual == null) return;
        if (expected != null && !expected.equals(actual)) {
            throw new AssertionError(message + " (Expected: " + expected + ", Got: " + actual + ")");
        }
    }

    private static void testDatabaseInit() {
        DatabaseManager.initializeDatabase();
        File dbFile = new File("plantcare.db");
        assertTrue(dbFile.exists(), "plantcare.db SQLite file must exist on disk");
        assertTrue(dbFile.length() > 0, "SQLite database must contain allocated tables");
    }

    private static void testSecurityAndAuth() {
        AuthService auth = new AuthService();
        String email = "alice_test_" + System.currentTimeMillis() + "@example.com";
        try {
            User user = auth.register("Alice Green", email, "secretPass123", "secretPass123");
            assertTrue(user != null, "User should be registered");
            assertEquals("Alice Green", user.getFullName(), "Full name must match");
            assertTrue(!user.getPasswordHash().equals("secretPass123"), "Password must be hashed, never plaintext");
            assertTrue(user.getSalt() != null && !user.getSalt().isEmpty(), "Salt must be present");

            // Verify login with correct password
            User loggedIn = auth.login(email, "secretPass123");
            assertTrue(loggedIn != null, "Login must succeed with valid credentials");
            assertEquals(user.getId(), loggedIn.getId(), "User ID must match");

            // Verify login failure with wrong password
            boolean failed = false;
            try {
                auth.login(email, "wrongPassword!");
            } catch (IllegalArgumentException e) {
                failed = true;
            }
            assertTrue(failed, "Login must fail with incorrect password");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void testValidation() {
        AuthService auth = new AuthService();
        String email = "bob_test_" + System.currentTimeMillis() + "@example.com";
        try {
            auth.register("Bob Brown", email, "password123", "password123");

            // Attempt duplicate registration
            boolean dupCaught = false;
            try {
                auth.register("Bob Duplicate", email, "password123", "password123");
            } catch (IllegalArgumentException e) {
                dupCaught = true;
            }
            assertTrue(dupCaught, "Duplicate email registration must be rejected");

            // Password mismatch
            boolean mismatchCaught = false;
            try {
                auth.register("Bob Mismatch", "mismatch@example.com", "pass1234", "pass5678");
            } catch (IllegalArgumentException e) {
                mismatchCaught = true;
            }
            assertTrue(mismatchCaught, "Password confirmation mismatch must be rejected");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void testUserIsolation() {
        AuthService auth = new AuthService();
        ScanDao scanDao = new ScanDao();
        PlantDao plantDao = new PlantDao();

        try {
            long ts = System.currentTimeMillis();
            User userA = auth.register("User A", "usera_" + ts + "@test.com", "pass123", "pass123");
            User userB = auth.register("User B", "userb_" + ts + "@test.com", "pass123", "pass123");

            // Add plant for User A
            Plant plantA = new Plant();
            plantA.setUserId(userA.getId());
            plantA.setPlantName("Alice Monstera");
            plantA.setSpeciesId("monstera");
            plantDao.addPlant(plantA);

            // User B checks plants
            List<Plant> plantsB = plantDao.getPlantsForUser(userB.getId());
            assertTrue(plantsB.isEmpty(), "User B must never see User A's private plants");

            // Add scan for User A
            ScanRecord scanA = new ScanRecord();
            scanA.setUserId(userA.getId());
            scanA.setPlantSpecies("Monstera Deliciosa");
            scanA.setProblemEn("Yellow leaves");
            scanA.setProblemUr("پتے پیلے ہونا");
            scanA.setDiagnosisEn("Chlorosis");
            scanA.setDiagnosisUr("کلوروسس");
            scanA.setRemedyEn("Reduce water");
            scanA.setRemedyUr("پانی کم کریں");
            scanDao.saveScan(scanA);

            // User B checks scans
            List<ScanRecord> scansB = scanDao.getScansForUser(userB.getId());
            assertTrue(scansB.isEmpty(), "User B must never see User A's private scans");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void testPlantProfiles() {
        List<PlantProfile> profiles = BotanicalKnowledgeBase.getAllPlantProfiles();
        assertTrue(profiles.size() >= 10, "Must have at least 10 documented plant profiles");

        PlantProfile monstera = BotanicalKnowledgeBase.getPlantProfile("monstera");
        assertTrue(monstera != null, "Monstera profile must exist");
        assertEquals("Monstera Deliciosa", monstera.getCommonName(), "Common name check");
        assertTrue(monstera.getSunlightHours() > 0, "Sunlight hours must be positive");
        assertTrue(monstera.getWateringIntervalDays() > 0, "Watering interval must be positive");
        assertTrue(monstera.getHumidityPercent() >= 40, "Humidity must be documented");

        PlantProfile snake = BotanicalKnowledgeBase.getPlantProfile("snake_plant");
        assertTrue(snake != null, "Snake plant profile must exist");
        assertTrue(snake.getWateringIntervalDays() > monstera.getWateringIntervalDays(),
            "Snake plant requires less frequent watering than Monstera");
    }

    private static void testDiagnosticEngineBilingual() {
        DiagnosticEngine engine = new DiagnosticEngine();

        // 1. Diagnose Yellow Leaves
        DiagnosisResult resYellow = engine.diagnose("Monstera", Arrays.asList("Yellow leaves"), null);
        assertTrue(resYellow.getProblemEn().toLowerCase().contains("yellow"), "Should diagnose yellow leaves in English");
        assertTrue(resYellow.getProblemUr().contains("پتے پیلے"), "Should provide problem in Urdu script");
        assertTrue(!resYellow.getRemediesEn().isEmpty(), "English remedies must be provided");
        assertTrue(!resYellow.getRemediesUr().isEmpty(), "Urdu remedies must be provided");
        assertTrue(!resYellow.getMedicinesEn().isEmpty(), "Safe plant medicine info must be present");
        assertTrue(!resYellow.getMedicinesUr().isEmpty(), "Urdu medicine info must be present");

        // 2. Diagnose Powdery Mildew
        DiagnosisResult resFungus = engine.diagnose("Rose", Arrays.asList("White powdery coating"), null);
        assertTrue(resFungus.getProblemEn().toLowerCase().contains("powdery"), "Should diagnose powdery mildew");
        assertTrue(resFungus.getProblemUr().contains("سفوفی") || resFungus.getProblemUr().contains("پھپھوندی"), "Urdu fungal diagnosis must be present");

        // 3. Diagnose Pest Infestation
        DiagnosisResult resPests = engine.diagnose("Hibiscus", Arrays.asList("Tiny insects, webbing, or sticky sap"), null);
        assertTrue(resPests.getProblemEn().toLowerCase().contains("pest"), "Should diagnose pest damage");
        assertTrue(resPests.getProblemUr().contains("کیڑوں"), "Urdu pest diagnosis must be present");
    }

    private static void testActivityLogging() {
        ActivityService actService = new ActivityService();
        int testUserId = 999999; // Mock ID or create user

        try {
            AuthService auth = new AuthService();
            User testUser = auth.register("Activity Tester", "act_" + System.currentTimeMillis() + "@test.local", "pass123", "pass123");

            actService.logActivity(testUser.getId(), "SCAN", "Scanned Peace Lily for testing");
            actService.logActivity(testUser.getId(), "GROWTH_LOGGED", "Recorded 25.0 cm height");

            List<ActivityLog> recents = actService.getRecentActivities(testUser.getId(), 5);
            assertTrue(recents.size() >= 2, "Must return recorded activity logs");
            assertTrue(recents.get(0).getDescription().contains("Recorded") || recents.get(0).getDescription().contains("Scanned"),
                "Activity description must match");

            Map<String, Integer> stats = actService.getUserStatistics(testUser.getId());
            assertTrue(stats.get("totalActivities") >= 2, "Total activities count must match");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void testGrowthTracking() {
        PlantDao plantDao = new PlantDao();
        GrowthDao growthDao = new GrowthDao();
        AuthService auth = new AuthService();

        try {
            User testUser = auth.register("Growth Tester", "growth_" + System.currentTimeMillis() + "@test.local", "pass123", "pass123");

            Plant plant = new Plant();
            plant.setUserId(testUser.getId());
            plant.setPlantName("Ficus Tree");
            plant.setSpeciesId("fiddle_leaf_fig");
            plant = plantDao.addPlant(plant);

            // Add 3 height records
            GrowthRecord g1 = new GrowthRecord();
            g1.setUserId(testUser.getId());
            g1.setPlantId(plant.getId());
            g1.setHeightCm(30.0);
            g1.setHealthStatus("Healthy");
            growthDao.addGrowthRecord(g1);

            GrowthRecord g2 = new GrowthRecord();
            g2.setUserId(testUser.getId());
            g2.setPlantId(plant.getId());
            g2.setHeightCm(33.5);
            g2.setHealthStatus("New Leaf");
            growthDao.addGrowthRecord(g2);

            GrowthRecord g3 = new GrowthRecord();
            g3.setUserId(testUser.getId());
            g3.setPlantId(plant.getId());
            g3.setHeightCm(36.0);
            g3.setHealthStatus("Thriving");
            growthDao.addGrowthRecord(g3);

            List<GrowthRecord> list = growthDao.getGrowthRecordsForPlant(plant.getId(), testUser.getId());
            assertEquals(3, list.size(), "Should have exactly 3 growth records");
            assertEquals(30.0, list.get(0).getHeightCm(), "First measurement height");
            assertEquals(36.0, list.get(2).getHeightCm(), "Third measurement height");

            // Verify persistence
            int count = growthDao.countGrowthRecords(testUser.getId());
            assertEquals(3, count, "Growth count in database");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static void testHealthyDiagnosisLogic() {
        DiagnosticEngine engine = new DiagnosticEngine();

        // 1. Symptom "Healthy foliage" must diagnose as healthy, NOT yellow leaves
        DiagnosisResult healthyFromSymptom = engine.diagnose("Monstera", Arrays.asList("Healthy foliage"), null);
        assertTrue(healthyFromSymptom.getProblemEn().toLowerCase().contains("healthy"),
            "Explicit 'Healthy foliage' symptom must return healthy diagnosis, not yellow leaves");
        assertTrue(healthyFromSymptom.getProblemUr().contains("صحت مند"),
            "Healthy diagnosis must be translated into authentic Urdu");
        assertEquals("fallback", healthyFromSymptom.getSource(), "Engine source must be fallback");

        // 2. High green ratio with low yellow and brown must diagnose as healthy
        DiagnosticEngine.ImageMetrics lushGreen = new DiagnosticEngine.ImageMetrics();
        lushGreen.greenRatio = 0.65;
        lushGreen.yellowRatio = 0.04;
        lushGreen.brownRatio = 0.02;
        lushGreen.brightness = 0.55;

        DiagnosisResult healthyFromMetrics = engine.diagnose("Monstera", null, lushGreen);
        assertTrue(healthyFromMetrics.getProblemEn().toLowerCase().contains("healthy"),
            "Mostly green image metrics must return healthy diagnosis, not yellow leaves");

        // 3. Yellow leaves should ONLY be returned when evidence supports it
        DiagnosticEngine.ImageMetrics chlorotic = new DiagnosticEngine.ImageMetrics();
        chlorotic.greenRatio = 0.20;
        chlorotic.yellowRatio = 0.35;
        chlorotic.brownRatio = 0.05;
        chlorotic.brightness = 0.60;

        DiagnosisResult yellowResult = engine.diagnose("Monstera", null, chlorotic);
        assertTrue(yellowResult.getProblemEn().toLowerCase().contains("yellow"),
            "High yellowRatio (0.35) must diagnose yellow leaves");

        // 4. Brown spots should be diagnosed when brownRatio is high
        DiagnosticEngine.ImageMetrics necrotic = new DiagnosticEngine.ImageMetrics();
        necrotic.greenRatio = 0.30;
        necrotic.yellowRatio = 0.05;
        necrotic.brownRatio = 0.25;
        necrotic.brightness = 0.40;

        DiagnosisResult spotsResult = engine.diagnose("Monstera", null, necrotic);
        assertTrue(spotsResult.getProblemEn().toLowerCase().contains("spot"),
            "High brownRatio (0.25) must diagnose leaf spots");
    }

    private static void testGeminiServiceFallbackWhenNoApiKey() {
        GeminiService service = new GeminiService() {
            @Override
            public String getApiKey() {
                return null; // Mock missing API key
            }
        };

        boolean caught = false;
        try {
            service.diagnose("dummyBase64Data", "image/jpeg", "Monstera", null);
        } catch (GeminiException e) {
            caught = true;
            assertEquals("no_api_key", e.getFallbackReason(), "Fallback reason must be no_api_key");
        }
        assertTrue(caught, "Missing GEMINI_API_KEY must throw GeminiException with no_api_key");
    }

    private static void testGeminiResponseParsing() {
        JsonObject innerObj = new JsonObject();
        innerObj.addProperty("problemEn", "Healthy Foliage");
        innerObj.addProperty("problemUr", "صحت مند پودا");
        innerObj.addProperty("explanationEn", "Leaf displays high chlorophyll vigor with zero necrotic lesions.");
        innerObj.addProperty("explanationUr", "پتے میں کلوروفل کی مقدار بہترین ہے اور کوئی دھبے موجود نہیں ہیں۔");
        innerObj.addProperty("detectedSpecies", "Monstera Deliciosa");
        innerObj.addProperty("confidence", "high");
        innerObj.addProperty("confidenceNoteEn", "Preliminary AI optical assessment.");
        innerObj.addProperty("confidenceNoteUr", "مصنوعی ذہانت کی ابتدائی تشخیص۔");

        JsonArray causesEn = new JsonArray();
        causesEn.add("Consistent watering");
        causesEn.add("Bright indirect light");
        innerObj.add("causesEn", causesEn);

        JsonArray causesUr = new JsonArray();
        causesUr.add("مناسب پانی");
        causesUr.add("بالواسطہ روشنی");
        innerObj.add("causesUr", causesUr);

        JsonArray symptomsEn = new JsonArray();
        symptomsEn.add("Deep green glossy leaf");
        innerObj.add("symptomsEn", symptomsEn);

        JsonArray symptomsUr = new JsonArray();
        symptomsUr.add("گہرے سبز چمکدار پتے");
        innerObj.add("symptomsUr", symptomsUr);

        JsonArray remediesEn = new JsonArray();
        remediesEn.add("Maintain current schedule");
        innerObj.add("remediesEn", remediesEn);

        JsonArray remediesUr = new JsonArray();
        remediesUr.add("موجودہ طریقہ کار برقرار رکھیں");
        innerObj.add("remediesUr", remediesUr);

        JsonArray medicinesEn = new JsonArray();
        medicinesEn.add("Cold-pressed organic neem oil as preventive foliage mist");
        innerObj.add("medicinesEn", medicinesEn);

        JsonArray medicinesUr = new JsonArray();
        medicinesUr.add("احتیاطی تدابیر کے لیے نامیاتی نیم کا تیل");
        innerObj.add("medicinesUr", medicinesUr);

        JsonArray warningsEn = new JsonArray();
        warningsEn.add("Avoid direct scorching noon sun");
        innerObj.add("warningsEn", warningsEn);

        JsonArray warningsUr = new JsonArray();
        warningsUr.add("دوپہر کی تیز دھوپ سے بچائیں");
        innerObj.add("warningsUr", warningsUr);

        JsonArray preventionEn = new JsonArray();
        preventionEn.add("Check soil moisture before watering");
        innerObj.add("preventionEn", preventionEn);

        JsonArray preventionUr = new JsonArray();
        preventionUr.add("پانی دینے سے پہلے نمی چیک کریں");
        innerObj.add("preventionUr", preventionUr);

        // Wrap into Gemini API envelope
        JsonObject root = new JsonObject();
        JsonArray candidates = new JsonArray();
        JsonObject cand = new JsonObject();
        JsonObject content = new JsonObject();
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", new Gson().toJson(innerObj));
        parts.add(part);
        content.add("parts", parts);
        cand.add("content", content);
        cand.addProperty("finishReason", "STOP");
        candidates.add(cand);
        root.add("candidates", candidates);

        String sampleCandidateJson = new Gson().toJson(root);

        try {
            DiagnosisResult result = GeminiService.parseGeminiResponse(sampleCandidateJson);
            assertEquals("gemini", result.getSource(), "Engine source must be gemini");
            assertEquals("Monstera Deliciosa", result.getDetectedSpecies(), "Detected species parsed");
            assertEquals("high", result.getConfidence(), "Confidence rating parsed");
            assertTrue(result.getProblemEn().contains("Healthy"), "Problem English parsed");
            assertTrue(result.getProblemUr().contains("صحت مند"), "Problem Urdu parsed in Urdu script");
            assertEquals(2, result.getCausesEn().size(), "Causes English array size");
            assertEquals(2, result.getCausesUr().size(), "Causes Urdu array size");
            assertTrue(result.getMedicinesEn().get(0).toLowerCase().contains("neem oil"), "Safe organic medicine parsed");
            assertTrue(result.getConfidenceNoteEn().contains("AI"), "Confidence note English parsed");
            assertTrue(result.getConfidenceNoteUr().contains("مصنوعی"), "Confidence note Urdu parsed");
        } catch (Exception e) {
            throw new RuntimeException("Gemini response parsing test failed", e);
        }
    }

    private static void testNonPlantDetectionParsing() {
        String sampleNonPlantJson = "{\n" +
            "  \"problemEn\": \"Not a Plant / Image Unclear\",\n" +
            "  \"problemUr\": \"پودا نہیں ہے / تصویر واضح نہیں ہے\",\n" +
            "  \"explanationEn\": \"The photo appears to show an office desk and laptop, not plant foliage.\",\n" +
            "  \"explanationUr\": \"تصویر میں دفتر کی میز اور لیپ ٹاپ نظر آ رہا ہے، کوئی پودا موجود نہیں۔\",\n" +
            "  \"detectedSpecies\": \"Non-plant object\",\n" +
            "  \"confidence\": \"high\",\n" +
            "  \"confidenceNoteEn\": \"Please upload a clear photo of a plant leaf or flower.\",\n" +
            "  \"confidenceNoteUr\": \"برائے مہربانی پودے کے پتے یا پھول کی واضح تصویر فراہم کریں۔\",\n" +
            "  \"causesEn\": [],\n" +
            "  \"causesUr\": [],\n" +
            "  \"symptomsEn\": [],\n" +
            "  \"symptomsUr\": [],\n" +
            "  \"remediesEn\": [\"Take a close-up photo of the plant in good lighting\"],\n" +
            "  \"remediesUr\": [\"اچھی روشنی میں پودے کے قریب سے تصویر لیں\"],\n" +
            "  \"medicinesEn\": [\"None required\"],\n" +
            "  \"medicinesUr\": [\"کسی دوا کی ضرورت نہیں\"],\n" +
            "  \"warningsEn\": [],\n" +
            "  \"warningsUr\": [],\n" +
            "  \"preventionEn\": [],\n" +
            "  \"preventionUr\": []\n" +
            "}";

        try {
            DiagnosisResult result = GeminiService.parseGeminiResponse(sampleNonPlantJson);
            assertEquals("gemini", result.getSource(), "Engine source must be gemini");
            assertEquals("Non-plant object", result.getDetectedSpecies(), "Non-plant detected species parsed");
            assertTrue(result.getProblemEn().contains("Not a Plant"), "English non-plant diagnosis parsed");
            assertTrue(result.getProblemUr().contains("پودا نہیں ہے"), "Urdu non-plant diagnosis in Urdu script parsed");
        } catch (Exception e) {
            throw new RuntimeException("Non-plant detection parsing test failed", e);
        }
    }
}
