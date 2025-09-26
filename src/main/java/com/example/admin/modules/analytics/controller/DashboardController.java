package com.example.admin.modules.analytics.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.analytics.service.DashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasAnyAuthority('admin','super_admin')")
public class DashboardController {
    private final DashboardService service;
    public DashboardController(DashboardService service){ this.service = service; }

    @GetMapping("/summary")
    public ApiResponse<?> summary(@RequestParam(defaultValue = "28") int days){
        return ApiResponse.ok(service.getSummary(days));
    }
}

