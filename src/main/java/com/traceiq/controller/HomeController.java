package com.traceiq.controller;

import com.traceiq.service.TraceSessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @Autowired
    private TraceSessionService sessionService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("totalSessions", sessionService.countAll());
        model.addAttribute("completedSessions", sessionService.countByStatus("COMPLETED"));
        model.addAttribute("recentSessions", sessionService.findAll().stream().limit(5).toList());
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }
}
