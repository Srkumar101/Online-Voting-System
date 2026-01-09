package com.example.authservice.controller;

import com.example.authservice.entity.User;
import com.example.authservice.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String phone = body.get("phone");
        String fullName = body.get("fullName");
        String nationalIdHash = body.get("nationalIdHash");
        User user = authService.register(email, phone, fullName, nationalIdHash);
        return ResponseEntity.ok(Map.of("userId", user.getId(), "status", "OTP_SENT"));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> body) {
        UUID userId = UUID.fromString(body.get("userId"));
        String code = body.get("code");
        Optional<String> tokenOpt = authService.verifyOtp(userId, code);
        return tokenOpt.map(token -> ResponseEntity.ok(Map.of("jwt", token))).orElseGet(() -> ResponseEntity.status(400).body(Map.of("error", "invalid_otp")));
    }
}
