package com.example.admin.modules.system.controller;

import com.example.admin.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    @GetMapping("/health")
    public ApiResponse<Map<String,Object>> health(){
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("status", "ok");
        data.put("timestamp", OffsetDateTime.now().toString());
        return ApiResponse.ok(data);
    }
}


