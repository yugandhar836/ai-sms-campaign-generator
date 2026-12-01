package com.aisms.campaign.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.aisms.campaign.dto.GenerateCampaignRequest;
import com.aisms.campaign.exception.ApiException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class GeminiServiceTest {
    private final GeminiService geminiService =
            new GeminiService(null, new ObjectMapper(), "gemini-3.5-flash-lite", "test-key");

    @Test
    void explainsGeminiQuotaOrRateLimit() {
        ApiException exception = geminiService.mapGeminiError(
                429, "{\"error\":{\"status\":\"RESOURCE_EXHAUSTED\"}}");

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, exception.getStatus());
        assertTrue(exception.getMessage().contains("Gemini API limits"));
    }

    @Test
    void explainsGeminiAuthenticationFailure() {
        ApiException exception = geminiService.mapGeminiError(
                403, "{\"error\":{\"status\":\"PERMISSION_DENIED\"}}");

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        assertTrue(exception.getMessage().contains("API key"));
    }

    @Test
    void explainsUnavailableModel() {
        ApiException exception = geminiService.mapGeminiError(
                404, "{\"error\":{\"status\":\"NOT_FOUND\"}}");

        assertTrue(exception.getMessage().contains("configured Gemini model is unavailable"));
    }

    @Test
    void sendsGeminiGenerateContentRequestAndParsesThreeVariants() throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .defaultHeader("x-goog-api-key", "test-key")
                .defaultHeader("Content-Type", "application/json");
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        GeminiService service = new GeminiService(builder.build(), mapper, "gemini-3.5-flash-lite", "test-key");
        String generated = mapper.writeValueAsString(Map.of(
                "variants", List.of("Message one", "Message two", "Message three")));
        String providerResponse = mapper.writeValueAsString(Map.of(
                "candidates", List.of(Map.of(
                        "content", Map.of("parts", List.of(Map.of("text", generated)))))));

        server.expect(requestTo(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "test-key"))
                .andExpect(jsonPath("$.generationConfig.responseMimeType").value("application/json"))
                .andRespond(withSuccess(providerResponse, MediaType.APPLICATION_JSON));

        List<String> messages = service.generate(new GenerateCampaignRequest(
                "Promote a sale", "Promotional", "Friendly", true, false));

        assertEquals(List.of("Message one", "Message two", "Message three"), messages);
        server.verify();
    }
}
