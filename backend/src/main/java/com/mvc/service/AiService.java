package com.mvc.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiService {

    @Value("${gms.key}")
    private String gmsKey;

    @Value("${gms.base-url}")
    private String baseUrl;

    @Value("${gms.model:gemini-2.5-pro}")
    private String model;

    // Config 없이 Service 내부에서 관리
    private final RestClient restClient = RestClient.builder()
            .build();

    public String generateText(String prompt) {
        Map<String, Object> payload = Map.of(
                "contents", List.of(
                        Map.of("parts", List.of(
                                Map.of("text", prompt)
                        ))
                )
        );

        Map<?, ?> response = restClient.post()
                .uri(baseUrl, uriBuilder -> uriBuilder
                        .path("/v1beta/models/{model}:generateContent")
                        .queryParam("key", gmsKey)
                        .build(model)
                )
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(Map.class);

        return extractText(response);
    }


    private String extractText(Map<?, ?> response) {
        if (response == null) return "";

        Object candidatesObj = response.get("candidates");
        if (!(candidatesObj instanceof List<?> candidates) || candidates.isEmpty()) return "";

        Object firstCandidateObj = candidates.get(0);
        if (!(firstCandidateObj instanceof Map<?, ?> firstCandidate)) return "";

        Object contentObj = firstCandidate.get("content");
        if (!(contentObj instanceof Map<?, ?> content)) return "";

        Object partsObj = content.get("parts");
        if (!(partsObj instanceof List<?> parts) || parts.isEmpty()) return "";

        StringBuilder sb = new StringBuilder();
        for (Object partObj : parts) {
            if (partObj instanceof Map<?, ?> part) {
                Object textObj = part.get("text");
                if (textObj instanceof String text) sb.append(text);
            }
        }
        return sb.toString().trim();
    }
}
