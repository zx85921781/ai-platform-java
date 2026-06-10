package com.aiplatform.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageService {

    @Value("${ai.openai.api-key}")
    private String apiKey;

    @Value("${ai.openai.base-url}")
    private String baseUrl;

    @Value("${ai.openai.image-model}")
    private String imageModel;

    public Map<String, Object> generateImage(String prompt, String size) throws Exception {
        if (size == null || size.isBlank()) {
            size = "1024x1024";
        }

        Map<String, Object> requestBody = Map.of(
                "model", imageModel,
                "prompt", prompt,
                "n", 1,
                "size", size,
                "quality", "standard",
                "style", "vivid"
        );

        WebClient client = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();

        Map response = client.post()
                .uri("/images/generations")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null) {
            throw new RuntimeException("图片生成返回为空");
        }

        // 提取生成的图片 URL
        java.util.List<Map<String, Object>> data = (java.util.List<Map<String, Object>>) response.get("data");
        if (data == null || data.isEmpty()) {
            throw new RuntimeException("未获取到生成的图片");
        }

        String imageUrl = (String) data.get(0).get("url");
        String revisedPrompt = (String) data.get(0).get("revised_prompt");

        // 下载图片并转 base64，解决 OpenAI URL 过期问题
        byte[] imageBytes = WebClient.create(imageUrl)
                .get()
                .retrieve()
                .bodyToMono(byte[].class)
                .block();

        if (imageBytes == null) {
            throw new RuntimeException("下载生成的图片失败");
        }

        String base64Image = "data:image/png;base64," +
                java.util.Base64.getEncoder().encodeToString(imageBytes);

        return Map.of(
                "imageUrl", base64Image,
                "revisedPrompt", revisedPrompt != null ? revisedPrompt : ""
        );
    }
}