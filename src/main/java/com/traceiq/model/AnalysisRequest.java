package com.traceiq.model;

public class AnalysisRequest {

    private String traceData;
    private String sessionType;
    private String additionalContext;

    public AnalysisRequest() {}

    public String getTraceData() { return traceData; }
    public void setTraceData(String traceData) { this.traceData = traceData; }

    public String getSessionType() { return sessionType; }
    public void setSessionType(String sessionType) { this.sessionType = sessionType; }

    public String getAdditionalContext() { return additionalContext; }
    public void setAdditionalContext(String additionalContext) { this.additionalContext = additionalContext; }
}
