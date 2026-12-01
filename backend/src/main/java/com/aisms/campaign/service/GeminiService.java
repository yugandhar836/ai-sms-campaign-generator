package com.aisms.campaign.service;

import com.aisms.campaign.dto.GenerateCampaignRequest;
import com.aisms.campaign.exception.ApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class GeminiService {
    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;
    private final String apiKey;

    public GeminiService(RestClient geminiRestClient, ObjectMapper objectMapper,
                         @Value("${gemini.model:gemini-3.5-flash-lite}") String model,
                         @Value("${gemini.api.key:}") String apiKey) {
        this.restClient = geminiRestClient;
        this.objectMapper = objectMapper;
        this.model = model;
        this.apiKey = apiKey;
    }

    public List<String> generate(GenerateCampaignRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "AI generation is not configured. Set the GEMINI_API_KEY environment variable.");
        }

        String emojiInstruction = Boolean.TRUE.equals(request.includeEmojis())
                ? "You may include appropriate emojis."
                : "Do not include any emojis.";
        String lengthInstruction = Boolean.TRUE.equals(request.strictLength())
                ? "Keep each message at or below 1600 characters and stay comfortably below the limit when possible."
                : "There is no strict character limit, but keep the message natural.";
        String systemPrompt = "You create concise, natural, customer-friendly SMS campaign content. "
                + "Do not invent coupon codes, prices, deadlines, guarantees, or unsupported claims. "
                + "Return only the requested JSON object.";
        String userPrompt = "Create exactly 3 distinct SMS variants.\n"
                + "Original request: " + request.prompt() + "\n"
                + "Campaign type: " + request.campaignType() + "\n"
                + "Tone: " + request.tone() + "\n"
                + lengthInstruction + "\n"
                + emojiInstruction + "\n"
                + "Keep each variant relevant to the requested business and avoid unnecessary explanations.";

        Map<String, Object> responseSchema = Map.of(
                "type", "OBJECT",
                "properties", Map.of(
                        "variants", Map.of("type", "ARRAY", "items", Map.of("type", "STRING"))),
                "required", List.of("variants"));
        Map<String, Object> requestBody = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                "contents", List.of(Map.of(
                        "role", "user",
                        "parts", List.of(Map.of("text", userPrompt)))),
                "generationConfig", Map.of(
                        "responseMimeType", "application/json",
                        "responseSchema", responseSchema,
                        "temperature", 0.8));

        try {
            JsonNode root = restClient.post()
                    .uri("/models/{model}:generateContent", model)
                    .body(requestBody)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (response, httpResponse) -> {
                        String errorBody = StreamUtils.copyToString(
                                httpResponse.getBody(), StandardCharsets.UTF_8);
                        throw mapGeminiError(httpResponse.getStatusCode().value(), errorBody);
                    })
                    .onStatus(HttpStatusCode::is5xxServerError, (response, httpResponse) -> {
                        throw new ApiException(HttpStatus.BAD_GATEWAY,
                                "Gemini is currently unavailable. Please try again later.");
                    })
                    .body(JsonNode.class);

            JsonNode parts = root.path("candidates").path(0).path("content").path("parts");
            StringBuilder generatedJson = new StringBuilder();
            if (parts.isArray()) {
                for (JsonNode part : parts) {
                    if (part.hasNonNull("text")) {
                        generatedJson.append(part.path("text").asText());
                    }
                }
            }
            if (generatedJson.isEmpty()) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Gemini returned no campaign content. Try rephrasing the prompt.");
            }

            JsonNode variants = objectMapper.readTree(generatedJson.toString()).path("variants");
            if (!variants.isArray() || variants.size() != 3) {
                throw new ApiException(HttpStatus.BAD_GATEWAY,
                        "Gemini did not return exactly 3 message variants. Please try again.");
            }
            List<String> messages = new ArrayList<>();
            variants.forEach(value -> messages.add(value.asText()));
            return messages;
        } catch (ApiException exception) {
            throw exception;
        } catch (RestClientException exception) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Could not connect to Gemini. Check the network and try again.");
        } catch (Exception exception) {
            throw new ApiException(HttpStatus.BAD_GATEWAY,
                    "Gemini returned malformed or missing campaign content.");
        }
    }

    ApiException mapGeminiError(int statusCode, String errorBody) {
        String providerStatus = "";
        String providerMessage = "";
        try {
            JsonNode error = objectMapper.readTree(errorBody).path("error");
            providerStatus = error.path("status").asText("");
            providerMessage = error.path("message").asText("");
        } catch (Exception ignored) {
            // Fall back to the HTTP status when Gemini's error body is missing or malformed.
        }

        if (statusCode == 401 || statusCode == 403
                || "UNAUTHENTICATED".equals(providerStatus)
                || "PERMISSION_DENIED".equals(providerStatus)
                || providerMessage.toLowerCase(java.util.Locale.ROOT).contains("api key not valid")) {
            return new ApiException(HttpStatus.BAD_GATEWAY,
                    "Gemini rejected the API key or the key does not have access to this model. "
                            + "Check the Gemini API key configuration.");
        }
        if (statusCode == 429 || "RESOURCE_EXHAUSTED".equals(providerStatus)) {
            return new ApiException(HttpStatus.TOO_MANY_REQUESTS,
                    "Gemini API quota or rate limit reached. Check the project's Gemini API limits "
                            + "and available quota, then try again.");
        }
        if (statusCode == 404 || "NOT_FOUND".equals(providerStatus)) {
            return new ApiException(HttpStatus.BAD_GATEWAY,
                    "The configured Gemini model is unavailable. Use a model enabled for your API key "
                            + "and restart the backend.");
        }
        if (statusCode == 400 || "INVALID_ARGUMENT".equals(providerStatus)) {
            return new ApiException(HttpStatus.BAD_GATEWAY,
                    "Gemini rejected the request settings. Check the model name and API key access, "
                            + "then restart the backend.");
        }
        return new ApiException(HttpStatus.BAD_GATEWAY,
                "Gemini rejected the request. Check the configured model and try again.");
    }
}
