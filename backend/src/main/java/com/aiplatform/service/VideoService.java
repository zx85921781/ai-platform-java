package com.aiplatform.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Slf4j
@Service
public class VideoService {

    @Value("${ai.replicate.api-key}")
    private String replicateApiKey;

    private static final String REPLICATE_API = "https://api.replicate.com/v1";

    public Map<String, Object> generateVideo(String prompt, String provider, String model) throws Exception {
        // 演示模式
        if ("demo".equals(provider)) {
            return Map.of(
                    "url", "https://storage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                    "provider", "演示模式",
                    "model", "Demo Video"
            );
        }

        // Replicate
        if ("replicate".equals(provider)) {
            if (replicateApiKey == null || replicateApiKey.isBlank()) {
                throw new RuntimeException("未配置 REPLICATE_API_KEY，请使用「演示模式」体验");
            }
            return generateWithReplicate(prompt, model);
        }

        // OpenAI Sora
        if ("openai-sora".equals(provider)) {
            throw new RuntimeException("OpenAI Sora 需要白名单权限，当前不可用");
        }

        throw new RuntimeException("不支持的服务商: " + provider);
    }

    private Map<String, Object> generateWithReplicate(String prompt, String model) throws Exception {
        WebClient client = WebClient.builder()
                .baseUrl(REPLICATE_API)
                .defaultHeader("Authorization", "Token " + replicateApiKey)
                .build();

        // 创建预测
        Map<String, Object> input = Map.of("prompt", prompt);
        Map<String, Object> body = Map.of("version", model, "input", input);

        Map prediction = client.post()
                .uri("/predictions")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (prediction == null) {
            throw new RuntimeException("Replicate 创建预测失败");
        }

        String predictionId = (String) prediction.get("id");

        // 轮询等待完成
        Map result = prediction;
        String status = (String) result.get("status");
        int maxRetries = 60; // 最多等待3分钟
        int retries = 0;

        while (!"succeeded".equals(status) && !"failed".equals(status)
                && !"canceled".equals(status) && retries < maxRetries) {
            Thread.sleep(3000);
            result = client.get()
                    .uri("/predictions/" + predictionId)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
            if (result != null) {
                status = (String) result.get("status");
            }
            retries++;
        }

        if ("failed".equals(status)) {
            throw new RuntimeException("视频生成失败: " + result.get("error"));
        }

        if (!"succeeded".equals(status)) {
            throw new RuntimeException("视频生成超时，请稍后重试");
        }

        Object output = result.get("output");
        String videoUrl = output instanceof String ? (String) output
                : output instanceof Map ? (String) ((Map) output).get("video")
                : output != null ? output.toString()
                : null;

        if (videoUrl == null) {
            throw new RuntimeException("未获取到生成的视频 URL");
        }

        return Map.of(
                "url", videoUrl,
                "provider", "Replicate",
                "model", model
        );
    }
}