package com.polishpro.backend.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController {

    @GetMapping("/api/admin/me")
    public String me(Authentication auth) {
        return "Admin login successful: " + auth.getName();
    }
}