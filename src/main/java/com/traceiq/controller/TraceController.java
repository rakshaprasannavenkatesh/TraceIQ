package com.traceiq.controller;

import com.traceiq.model.TraceSession;
import com.traceiq.service.GeminiService;
import com.traceiq.service.TraceSessionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/trace")
public class TraceController {

    private static final Logger logger = LoggerFactory.getLogger(TraceController.class);

    @Autowired
    private GeminiService geminiService;

    @Autowired
    private TraceSessionService sessionService;

    /** Show the new trace form */
    @GetMapping("/new")
    public String newTrace(Model model) {
        model.addAttribute("sessionTypes", List.of(
                new String[]{"LOG_ANALYSIS", "Log Analysis"},
                new String[]{"CODE_TRACE", "Code Trace"},
                new String[]{"PERFORMANCE", "Performance Analysis"},
                new String[]{"SECURITY", "Security Analysis"}
        ));
        return "trace/new";
    }

    /** Submit trace for analysis */
    @PostMapping("/analyze")
    public String analyzeTrace(
            @RequestParam("title") String title,
            @RequestParam("traceData") String traceData,
            @RequestParam("sessionType") String sessionType,
            @RequestParam(value = "additionalContext", required = false) String additionalContext,
            RedirectAttributes redirectAttributes) {

        logger.info("Analyzing trace of type: {}, data length: {}", sessionType, traceData.length());

        TraceSession session = sessionService.createSession(title, traceData, sessionType);
        sessionService.updateSession(session.getId(), null, "ANALYZING");

        try {
            String fullInput = traceData;
            if (additionalContext != null && !additionalContext.isBlank()) {
                fullInput += "\n\nAdditional context: " + additionalContext;
            }
            String result = geminiService.analyzeTrace(fullInput, sessionType);
            sessionService.updateSession(session.getId(), result, "COMPLETED");
        } catch (Exception e) {
            logger.error("Analysis failed: {}", e.getMessage(), e);
            sessionService.updateSession(session.getId(),
                    "Analysis failed: " + e.getMessage(), "ERROR");
        }

        return "redirect:/trace/" + session.getId();
    }

    /** View an existing session */
    @GetMapping("/{id}")
    public String viewSession(@PathVariable String id, Model model) {
        Optional<TraceSession> sessionOpt = sessionService.findById(id);
        if (sessionOpt.isEmpty()) {
            return "redirect:/trace/history";
        }
        model.addAttribute("session", sessionOpt.get());
        return "trace/view";
    }

    /** List all sessions */
    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("sessions", sessionService.findAll());
        return "trace/history";
    }

    /** Delete a session */
    @PostMapping("/{id}/delete")
    public String deleteSession(@PathVariable String id, RedirectAttributes redirectAttributes) {
        sessionService.deleteSession(id);
        redirectAttributes.addFlashAttribute("message", "Session deleted successfully.");
        return "redirect:/trace/history";
    }
}
