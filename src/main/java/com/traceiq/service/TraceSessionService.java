package com.traceiq.service;

import com.traceiq.model.TraceSession;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory session store for trace analysis sessions.
 * In production this would be backed by a database.
 */
@Service
public class TraceSessionService {

    private final Map<String, TraceSession> sessions = new ConcurrentHashMap<>();

    public TraceSession createSession(String title, String traceInput, String sessionType) {
        TraceSession session = new TraceSession();
        session.setTitle(title != null && !title.isBlank() ? title : "Session " + (sessions.size() + 1));
        session.setTraceInput(traceInput);
        session.setSessionType(sessionType);
        session.setStatus("PENDING");
        sessions.put(session.getId(), session);
        return session;
    }

    public Optional<TraceSession> findById(String id) {
        return Optional.ofNullable(sessions.get(id));
    }

    public List<TraceSession> findAll() {
        List<TraceSession> list = new ArrayList<>(sessions.values());
        list.sort(Comparator.comparing(TraceSession::getCreatedAt).reversed());
        return list;
    }

    public TraceSession updateSession(String id, String analysisResult, String status) {
        TraceSession session = sessions.get(id);
        if (session != null) {
            session.setAnalysisResult(analysisResult);
            session.setStatus(status);
            session.setUpdatedAt(LocalDateTime.now());
        }
        return session;
    }

    public void deleteSession(String id) {
        sessions.remove(id);
    }

    public long countByStatus(String status) {
        return sessions.values().stream()
                .filter(s -> status.equals(s.getStatus()))
                .count();
    }

    public long countAll() {
        return sessions.size();
    }
}
