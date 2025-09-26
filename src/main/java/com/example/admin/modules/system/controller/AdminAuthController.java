// modules/system/controller/AdminAuthController.java
package com.example.admin.modules.system.controller;

import com.example.admin.common.api.ApiResponse;
import com.example.admin.modules.system.entity.AdminUser;
import com.example.admin.modules.system.repo.AdminUserRepository;
import com.example.admin.security.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;
import javax.validation.constraints.NotBlank;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import javax.validation.Valid;
import javax.validation.constraints.Email;

@RestController
@RequestMapping("/api/admin")
public class AdminAuthController {
    private final AdminUserRepository repo;
    private final BCryptPasswordEncoder encoder;
    private final JwtUtil jwtUtil;
    private final com.example.admin.security.CaptchaService captchaService;
    private final boolean requireCaptcha;
    public AdminAuthController(AdminUserRepository r, BCryptPasswordEncoder e, JwtUtil jwtUtil,
                               com.example.admin.security.CaptchaService cs,
                               @org.springframework.beans.factory.annotation.Value("${app.auth.require-captcha:false}") boolean rc){
        this.repo=r; this.encoder=e; this.jwtUtil=jwtUtil; this.captchaService=cs; this.requireCaptcha=rc;
    }

    @PostMapping("/login")
    public ApiResponse<?> login(@Valid @RequestBody LoginReq req){
        if (requireCaptcha) {
            if (req.captchaId==null || req.captchaAnswer==null || !captchaService.validate(req.captchaId, req.captchaAnswer))
                return ApiResponse.fail("验证码错误");
        }
        AdminUser u = repo.findByUsernameAndIsActiveTrue(req.username)
                .orElseThrow(()->new IllegalArgumentException("用户名或密码错误"));
        if (!encoder.matches(req.password, u.getPassword_hash())) throw new IllegalArgumentException("用户名或密码错误");
        String token = jwtUtil.createToken(u.getUsername(), u.getRole());
        Map<String,Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("user", u);
        return ApiResponse.ok(data);
    }
    public static class LoginReq{
        @NotBlank
        public String username;
        @NotBlank
        public String password;
        public String captchaId; public Integer captchaAnswer; }

    @GetMapping("/profile")
    public ApiResponse<?> profile(){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth==null) return ApiResponse.fail("未登录");
        String username = String.valueOf(auth.getPrincipal());
        AdminUser u = repo.findByUsernameAndIsActiveTrue(username).orElse(null);
        return ApiResponse.ok(u);
    }

    @PostMapping("/change-password")
    public ApiResponse<?> changePassword(@Valid @RequestBody ChangePasswordReq req){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth==null) return ApiResponse.fail("未登录");
        String username = String.valueOf(auth.getPrincipal());
        AdminUser u = repo.findByUsernameAndIsActiveTrue(username).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (!encoder.matches(req.oldPassword, u.getPassword_hash()))
            return ApiResponse.fail("原密码错误");
        u.setPassword_hash(encoder.encode(req.newPassword));
        repo.save(u);
        return ApiResponse.ok(null);
    }
    public static class ChangePasswordReq{
        @NotBlank public String oldPassword;
        @NotBlank public String newPassword;
    }

    @PutMapping("/profile")
    public ApiResponse<?> updateProfile(@Valid @RequestBody UpdateProfileReq req){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth==null) return ApiResponse.fail("未登录");
        String username = String.valueOf(auth.getPrincipal());
        AdminUser u = repo.findByUsernameAndIsActiveTrue(username).orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        u.setEmail(req.email);
        u.setFull_name(req.full_name);
        repo.save(u);
        return ApiResponse.ok(u);
    }
    public static class UpdateProfileReq{
        @Email @NotBlank public String email;
        public String full_name;
    }
}
