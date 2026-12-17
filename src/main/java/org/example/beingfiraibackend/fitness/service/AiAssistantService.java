package org.example.beingfiraibackend.fitness.service;

import lombok.extern.slf4j.Slf4j;
import org.example.beingfiraibackend.fitness.entity.WorkoutPlan;
import org.example.beingfiraibackend.fitness.models.response.FoodAnalysisResponse;
import org.example.beingfiraibackend.identity.entity.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
public class AiAssistantService {

    private static final String GEMINI_URL_TEMPLATE =
            "https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={key}";

    @Value("${app.ai.api-key:}")
    private String apiKey;

    @Value("${app.ai.model:gemini-2.5-flash}")
    private String model;

    private final RestClient restClient = RestClient.create();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public FoodAnalysisResponse analyzeFoodImage(MultipartFile image) {
        String filename = image.getOriginalFilename();
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                return callGeminiFoodAnalysis(image);
            } catch (Exception ex) {
                log.warn("Gemini food analysis failed, using fallback response: {}", ex.getMessage());
            }
        }
        return fallbackFoodAnalysis(filename);
    }

    public String generateTrainerReply(String userMessage, User user, WorkoutPlan todayPlan) {
        if (apiKey != null && !apiKey.isBlank()) {
            try {
                return callGeminiTrainerChat(userMessage, user, todayPlan);
            } catch (Exception ex) {
                log.warn("Gemini trainer chat failed, using fallback response: {}", ex.getMessage());
            }
        }
        return fallbackTrainerReply(userMessage, user, todayPlan);
    }

    private FoodAnalysisResponse callGeminiFoodAnalysis(MultipartFile image) throws Exception {
        String mimeType = image.getContentType() != null ? image.getContentType() : "image/jpeg";
        String base64Data = Base64.getEncoder().encodeToString(image.getBytes());

        String prompt = "Analyze this meal image and respond ONLY with a JSON object containing these exact numeric/string fields: "
                + "{\"name\": string, \"calories\": number, \"protein\": number, \"carbs\": number, \"fat\": number, \"portion\": number}. "
                + "All nutrition values should represent the estimated portion in grams.";

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(
                                Map.of("text", prompt),
                                Map.of("inline_data", Map.of(
                                        "mime_type", mimeType,
                                        "data", base64Data
                                ))
                        )
                )),
                "generationConfig", Map.of("responseMimeType", "application/json")
        );

        String responseText = callGemini(body);
        String cleanedJson = stripCodeFences(responseText);
        JsonNode json = objectMapper.readTree(cleanedJson);

        String name = json.path("name").asString("Analyzed Meal");
        double calories = Math.max(0, json.path("calories").asDouble(450));
        double protein = Math.max(0, json.path("protein").asDouble(25));
        double carbs = Math.max(0, json.path("carbs").asDouble(45));
        double fat = Math.max(0, json.path("fat").asDouble(15));
        double portion = Math.max(1, json.path("portion").asDouble(300));

        return new FoodAnalysisResponse(name, calories, protein, carbs, fat, portion);
    }

    private String callGeminiTrainerChat(String userMessage, User user, WorkoutPlan todayPlan) throws Exception {
        String planSummary = todayPlan == null
                ? "No workout started yet today."
                : String.format("Today's plan: %s (%d min, status %s).",
                todayPlan.getType(), todayPlan.getDurationMinutes(), todayPlan.getStatus());

        String prompt = String.format(
                "You are a concise, encouraging fitness and nutrition coach. "
                        + "User daily goals: %d kcal, %.1f L water. %s "
                        + "Keep your answer practical and under 3 sentences. User question: %s",
                user.getCaloriesGoal(),
                user.getWaterGoalLiters(),
                planSummary,
                userMessage
        );

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(Map.of("text", prompt))
                ))
        );

        String reply = callGemini(body);
        if (reply == null || reply.isBlank()) {
            return fallbackTrainerReply(userMessage, user, todayPlan);
        }
        return reply.trim();
    }

    private String callGemini(Map<String, Object> requestBody) {
        String rawResponse = restClient.post()
                .uri(GEMINI_URL_TEMPLATE, model, apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        JsonNode root = objectMapper.readTree(rawResponse);
        JsonNode textNode = root.path("candidates").path(0)
                .path("content").path("parts").path(0).path("text");
        if (textNode.isMissingNode() || textNode.isNull()) {
            throw new IllegalStateException("Empty Gemini response");
        }
        return textNode.asString();
    }

    private String stripCodeFences(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceFirst("^```(?:json)?\\s*", "");
            trimmed = trimmed.replaceFirst("\\s*```$", "");
        }
        return trimmed.trim();
    }

    FoodAnalysisResponse fallbackFoodAnalysis(String filename) {
        String lower = filename == null ? "" : filename.toLowerCase(Locale.ROOT);
        if (lower.contains("chicken")) {
            return new FoodAnalysisResponse("Grilled Chicken Breast", 330, 42, 4, 14, 220);
        }
        if (lower.contains("salad")) {
            return new FoodAnalysisResponse("Fresh Garden Salad", 240, 12, 18, 14, 280);
        }
        if (lower.contains("oat")) {
            return new FoodAnalysisResponse("Oatmeal with Berries", 340, 13, 56, 7, 300);
        }
        if (lower.contains("pasta")) {
            return new FoodAnalysisResponse("Pasta Bowl", 560, 20, 78, 18, 360);
        }
        if (lower.contains("pizza")) {
            return new FoodAnalysisResponse("Cheese Pizza Slice", 620, 26, 68, 26, 260);
        }
        if (lower.contains("salmon") || lower.contains("fish")) {
            return new FoodAnalysisResponse("Baked Salmon & Veggies", 460, 38, 18, 26, 300);
        }
        if (lower.contains("egg")) {
            return new FoodAnalysisResponse("Scrambled Eggs & Toast", 380, 22, 30, 18, 240);
        }
        return new FoodAnalysisResponse("Balanced Protein Bowl", 480, 34, 48, 16, 320);
    }

    String fallbackTrainerReply(String userMessage, User user, WorkoutPlan todayPlan) {
        String lower = userMessage == null ? "" : userMessage.toLowerCase(Locale.ROOT);
        if (lower.contains("protein")) {
            return "Aim for 25-35g of lean protein per meal—chicken, eggs, Greek yogurt, or tofu help support muscle recovery.";
        }
        if (lower.contains("water") || lower.contains("hydrat")) {
            return String.format("Your daily target is %.1f L of water. Keep a bottle nearby and sip steadily before and after training.",
                    user.getWaterGoalLiters());
        }
        if (lower.contains("sore") || lower.contains("rest") || lower.contains("recover")) {
            return "Light mobility work, a 15-minute walk, and 7-9 hours of sleep will speed up muscle recovery.";
        }
        if (lower.contains("cardio") || lower.contains("run")) {
            return "Try 20-30 minutes of Zone 2 cardio at a conversational pace to build endurance without burning out.";
        }
        if (lower.contains("weight") || lower.contains("lose") || lower.contains("cut") || lower.contains("calor")) {
            return String.format("Stay close to your %d kcal daily goal with high-volume veggies and protein to stay full.",
                    user.getCaloriesGoal());
        }
        if (todayPlan != null) {
            return String.format("For today's %s session (%d min), focus on controlled form, steady breathing, and progressive effort.",
                    todayPlan.getType(), todayPlan.getDurationMinutes());
        }
        return "Warm up for 5 minutes, keep controlled form across every set, and finish with light stretching and water.";
    }
}
