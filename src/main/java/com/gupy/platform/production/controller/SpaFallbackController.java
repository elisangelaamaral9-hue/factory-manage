package com.gupy.platform.production.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaFallbackController {

    @GetMapping({"/", "/products", "/products/**", "/raw-materials", "/raw-materials/**"})
    public String forwardToIndex() {
        return "forward:/index.html";
    }
}
