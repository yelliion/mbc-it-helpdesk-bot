package com.mbc.helpdesk.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Google Gemini API(Generative Language API)를 REST로 직접 호출하는 얇은 클라이언트.
 * 임베딩(embedContent)과 답변 생성(generateContent) 두 가지를 지원한다.
 */
@Component
public class GeminiClient {

    private static final String BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/";

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final ApiKeyHolder apiKeyHolder;

    @Value("${gemini.chat-model}")
    private String chatModel;

    @Value("${gemini.embedding-model}")
    private String embeddingModel;

    public GeminiClient(ApiKeyHolder apiKeyHolder) {
        this.apiKeyHolder = apiKeyHolder;
    }

    public boolean isConfigured() {
        return apiKeyHolder.isConfigured();
    }

    public double[] embed(String text) {
        requireApiKey();
        ObjectNode body = objectMapper.createObjectNode();
        ObjectNode content = body.putObject("content");
        ArrayNode parts = content.putArray("parts");
        parts.addObject().put("text", text);

        JsonNode response = post(embeddingModel + ":embedContent", body);
        JsonNode values = response.path("embedding").path("values");
        double[] vector = new double[values.size()];
        for (int i = 0; i < values.size(); i++) {
            vector[i] = values.get(i).asDouble();
        }
        return vector;
    }

    public String generate(String systemInstruction, String userPrompt) {
        requireApiKey();
        ObjectNode body = objectMapper.createObjectNode();

        ObjectNode system = body.putObject("systemInstruction");
        ArrayNode systemParts = system.putArray("parts");
        systemParts.addObject().put("text", systemInstruction);

        ArrayNode contents = body.putArray("contents");
        ObjectNode userContent = contents.addObject();
        userContent.put("role", "user");
        ArrayNode userParts = userContent.putArray("parts");
        userParts.addObject().put("text", userPrompt);

        ObjectNode generationConfig = body.putObject("generationConfig");
        generationConfig.put("maxOutputTokens", 2048);

        JsonNode response = post(chatModel + ":generateContent", body);
        JsonNode candidates = response.path("candidates");
        if (candidates.isEmpty()) {
            return "모델이 응답을 생성하지 못했습니다. (candidates 비어있음)";
        }
        JsonNode partsNode = candidates.get(0).path("content").path("parts");
        StringBuilder sb = new StringBuilder();
        for (JsonNode part : partsNode) {
            sb.append(part.path("text").asText(""));
        }
        return sb.toString();
    }

    private JsonNode post(String pathAndAction, ObjectNode body) {
        try {
            String url = BASE_URL + pathAndAction + "?key=" + apiKeyHolder.getApiKey();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(60))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body), StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            JsonNode json = objectMapper.readTree(response.body());
            if (response.statusCode() >= 400) {
                String message = json.path("error").path("message").asText(response.body());
                throw new GeminiApiException(response.statusCode(), message);
            }
            return json;
        } catch (IOException e) {
            throw new GeminiApiException(0, "네트워크 오류: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new GeminiApiException(0, "요청이 중단되었습니다.");
        }
    }

    private void requireApiKey() {
        if (!isConfigured()) {
            throw new GeminiApiException(401, "Gemini API 키가 설정되지 않았습니다. 화면에서 키를 입력해주세요.");
        }
    }

    public static class GeminiApiException extends RuntimeException {
        private final int statusCode;

        public GeminiApiException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }

        public int getStatusCode() {
            return statusCode;
        }
    }
}
