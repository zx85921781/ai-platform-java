package com.aiplatform.controller;

import com.aiplatform.dto.VideoRequest;
import com.aiplatform.service.VideoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/video")
@RequiredArgsConstructor
public class VideoController {

    private final VideoService videoService;

    @PostMapping
    public ResponseEntity<?> generateVideo(@RequestBody VideoRequest request) {
        try {
            if (request.getPrompt() == null || request.getPrompt().isBlank()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "请输入视频描述"));
            }

            Map<String, Object> result = videoService.generateVideo(
                    request.getPrompt(),
                    request.getProvider() != null ? request.getProvider() : "demo",
                    request.getModel() != null ? request.getModel() : "demo"
            );
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}