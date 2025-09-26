package com.example.admin.test;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class TestS {
    public static void main(String[] args) {


        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String raw = "admin123"; // 明文密码
        System.out.println("BCrypt hash: " + encoder.encode(raw));
    }
}
