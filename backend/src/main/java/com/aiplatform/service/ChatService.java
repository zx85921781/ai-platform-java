package com.aiplatform.service;

import com.aiplatform.dto.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    @Value("${ai.openai.api-key}")
    private String apiKey;

    @Value("${ai.openai.base-url}")
    private String baseUrl;

    @Value("${ai.openai.chat-model}")
    private String chatModel;

    private final ObjectMapper objectMapper;

    public Flux<String> streamChat(List<ChatMessage> messages) {
        List<Map<String, String>> apiMessages = new ArrayList<>();
        apiMessages.add(Map.of("role", "system", "content",
                "你是一个智能 AI 助手。请用中文回复用户的问题。回答要准确、友好、有帮助。支持 Markdown 格式。"));

        for (ChatMessage msg : messages) {
            apiMessages.add(Map.of("role", msg.getRole(), "content", msg.getContent()));
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", chatModel);
        requestBody.put("messages", apiMessages);
        requestBody.put("stream", true);
        requestBody.put("max_tokens", 4096);
        requestBody.put("temperature", 0.7);

        WebClient client = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();

        return client.post()
                .uri("/chat/completions")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToFlux(String.class)
                .concatWithValues("[DONE]")
                .doOnError(e -> log.error("Chat stream error", e));
    }
}