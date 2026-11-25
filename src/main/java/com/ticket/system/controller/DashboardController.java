package com.ticket.system.controller;

import com.ticket.system.dto.DashboardResponse;
import com.ticket.system.service.DashboardService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // GET DASHBOARD STATISTICS
    @GetMapping
    public DashboardResponse getDashboard() {

        return dashboardService.getDashboard();
    }
}