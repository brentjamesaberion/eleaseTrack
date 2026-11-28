package com.eleasetrack.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.eleasetrack.service.LoginService;

/** The web part of login. The checking happens in LoginService. */
@RestController
public class LoginController {

    private final LoginService loginService;

    // Spring sees this constructor and hands us the service automatically.
    public LoginController(LoginService loginService) {
        this.loginService = loginService;
    }

    /** POST /api/login   body: {"username": "...", "password": "..."} */
    @PostMapping("/api/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body) {
        return loginService.login(body.getOrDefault("username", ""), body.getOrDefault("password", ""));
    }
}
