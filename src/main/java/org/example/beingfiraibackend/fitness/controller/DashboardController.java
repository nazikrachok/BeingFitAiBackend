package org.example.beingfiraibackend.fitness.controller;

import lombok.RequiredArgsConstructor;
import org.example.beingfiraibackend.fitness.models.response.DashboardResponse;
import org.example.beingfiraibackend.fitness.service.DashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/today")
    public ResponseEntity<DashboardResponse> getTodayDashboard(Principal principal) {
        return ResponseEntity.ok(dashboardService.getTodayDashboard(principal.getName()));
    }
}
