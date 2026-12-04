package com.traceiq.controller;

import com.traceiq.service.GeminiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST API controller — used by the frontend JavaScript for AJAX calls.
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private static final Logger logger = LoggerFactory.getLogger(ApiController.class);

    @Autowired
    private GeminiService geminiService;

    /** Quick AI chat endpoint */
    @PostMapping("/chat")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> request) {
        String message = request.getOrDefault("message", "");
        String context = request.getOrDefault("context", "");

        if (message.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Message cannot be empty"));
        }

        logger.debug("Chat request: {}", message);

        String prompt;
        if (context != null && !context.isBlank()) {
            prompt = "You are TraceIQ, an AI trace analysis assistant. "
                    + "Context:\n" + context + "\n\nUser: " + message;
        } else {
            prompt = "You are TraceIQ, an AI trace and log analysis assistant. "
                    + "Help the user with their question: " + message;
        }

        String response = geminiService.generateContent(prompt);
        return ResponseEntity.ok(Map.of("response", response));
    }

    /** Quick trace analysis endpoint (returns JSON) */
    @PostMapping("/analyze")
    public ResponseEntity<Map<String, String>> quickAnalyze(@RequestBody Map<String, String> request) {
        String traceData = request.getOrDefault("traceData", "");
        String sessionType = request.getOrDefault("sessionType", "LOG_ANALYSIS");

        if (traceData.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Trace data cannot be empty"));
        }

        String result = geminiService.analyzeTrace(traceData, sessionType);
        return ResponseEntity.ok(Map.of("result", result, "sessionType", sessionType));
    }

    /** Health check */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "TraceIQ"));
    }
}
