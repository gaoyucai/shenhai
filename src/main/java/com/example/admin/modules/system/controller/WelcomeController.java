// modules/system/controller/WelcomeController.java
package com.example.admin.modules.system.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WelcomeController {
    @GetMapping("/")
    public String root(){
        return "redirect:/swagger-ui.html";
    }

    @GetMapping("/api")
    public String apiRoot(){
        return "redirect:/api/health";
    }
}


