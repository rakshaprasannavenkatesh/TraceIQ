package com.traceiq.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class TraceSession {

    private String id;
    private String title;
    private String traceInput;
    private String analysisResult;
    private String status; // PENDING, ANALYZING, COMPLETED, ERROR
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String sessionType; // LOG_ANALYSIS, CODE_TRACE, PERFORMANCE, SECURITY

    public TraceSession() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        this.status = "PENDING";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTraceInput() { return traceInput; }
    public void setTraceInput(String traceInput) { this.traceInput = traceInput; }

    public String getAnalysisResult() { return analysisResult; }
    public void setAnalysisResult(String analysisResult) { this.analysisResult = analysisResult; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getSessionType() { return sessionType; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }
}
