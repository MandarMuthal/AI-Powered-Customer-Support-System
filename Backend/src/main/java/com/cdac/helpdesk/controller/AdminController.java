package com.cdac.helpdesk.controller;

import com.cdac.helpdesk.service.DashboardService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {
    private final DashboardService dash;

    @GetMapping("/dashboard")
    public Map<String, Object> dashboard() { return dash.dashboard(); }

    @GetMapping("/analytics/summary")
    public Map<String, Object> analytics() { return dash.analytics(); }
}
