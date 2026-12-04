package com.traceiq.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.traceiq.config.GeminiConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeminiService {

    private static final Logger logger = LoggerFactory.getLogger(GeminiService.class);

    @Autowired
    private GeminiConfig geminiConfig;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Send a prompt to the Gemini API and return the text response.
     */
    public String generateContent(String prompt) {
        try {
            String url = geminiConfig.getBaseUrl() + "/"
                    + geminiConfig.getModel() + ":generateContent?key="
                    + geminiConfig.getApiKey();

            // Build request body
            ObjectNode requestBody = objectMapper.createObjectNode();
            ArrayNode contents = requestBody.putArray("contents");
            ObjectNode content = contents.addObject();
            ArrayNode parts = content.putArray("parts");
            ObjectNode part = parts.addObject();
            part.put("text", prompt);

            // Add generation config
            ObjectNode generationConfig = requestBody.putObject("generationConfig");
            generationConfig.put("temperature", 0.7);
            generationConfig.put("maxOutputTokens", 8192);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> entity = new HttpEntity<>(
                    objectMapper.writeValueAsString(requestBody), headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                return extractTextFromResponse(response.getBody());
            }

            return "No response received from Gemini API.";

        } catch (Exception e) {
            logger.error("Error calling Gemini API: {}", e.getMessage(), e);
            return "Error communicating with Gemini AI: " + e.getMessage();
        }
    }

    /**
     * Analyse a stack trace / log snippet.
     */
    public String analyzeTrace(String traceData, String sessionType) {
        String systemPrompt = buildSystemPrompt(sessionType);
        String fullPrompt = systemPrompt + "\n\nTrace/Log Data to analyze:\n```\n" + traceData + "\n```\n\n"
                + "Please provide a detailed analysis including:\n"
                + "1. Root cause identification\n"
                + "2. Error patterns and anomalies\n"
                + "3. Affected components\n"
                + "4. Recommended fixes\n"
                + "5. Prevention strategies\n"
                + "Format your response in a clear, structured way with sections and bullet points.";
        return generateContent(fullPrompt);
    }

    /**
     * Ask a follow-up question about an already-analysed trace.
     */
    public String askFollowUp(String question, String originalTrace) {
        String prompt = "You are TraceIQ, an expert AI trace and log analysis assistant.\n\n"
                + "Original trace/log context:\n```\n" + originalTrace + "\n```\n\n"
                + "User question: " + question + "\n\n"
                + "Please answer the question based on the trace context provided.";
        return generateContent(prompt);
    }

    /**
     * Generate a summary / insights for the dashboard.
     */
    public String generateInsights(String traceData) {
        String prompt = "You are TraceIQ, an AI trace analysis expert. "
                + "Provide a concise executive summary (3-5 sentences) of the following trace/log data, "
                + "highlighting the most critical issues and overall system health:\n\n"
                + traceData;
        return generateContent(prompt);
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private String buildSystemPrompt(String sessionType) {
        return switch (sessionType != null ? sessionType : "LOG_ANALYSIS") {
            case "CODE_TRACE" ->
                    "You are TraceIQ, an expert AI assistant specialised in code execution trace analysis. "
                    + "Analyse the provided code trace to identify bugs, performance bottlenecks, and logical errors.";
            case "PERFORMANCE" ->
                    "You are TraceIQ, an expert AI assistant specialised in performance analysis. "
                    + "Analyse the provided data to identify performance bottlenecks, memory leaks, and slow operations.";
            case "SECURITY" ->
                    "You are TraceIQ, an expert AI assistant specialised in security analysis. "
                    + "Analyse the provided logs for security vulnerabilities, suspicious patterns, and potential threats.";
            default ->
                    "You are TraceIQ, an expert AI assistant specialised in log and trace analysis. "
                    + "Analyse the provided log data to identify errors, warnings, and system issues.";
        };
    }

    private String extractTextFromResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode candidates = root.path("candidates");
        if (candidates.isArray() && candidates.size() > 0) {
            JsonNode firstCandidate = candidates.get(0);
            JsonNode contentNode = firstCandidate.path("content");
            JsonNode parts = contentNode.path("parts");
            if (parts.isArray() && parts.size() > 0) {
                return parts.get(0).path("text").asText();
            }
        }
        // Fallback: check for error message
        JsonNode error = root.path("error");
        if (!error.isMissingNode()) {
            return "Gemini API Error: " + error.path("message").asText();
        }
        return "Could not extract response from Gemini API.";
    }
}
