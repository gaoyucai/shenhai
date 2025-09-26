package com.example.admin.security;

import com.example.admin.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class CaptchaController {
    private final CaptchaService service;
    public CaptchaController(CaptchaService s){ this.service=s; }

    @GetMapping("/captcha")
    public ApiResponse<?> get(){ return ApiResponse.ok(service.generate()); }
}

