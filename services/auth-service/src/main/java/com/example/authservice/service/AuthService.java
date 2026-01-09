package com.example.authservice.service;

import com.example.authservice.entity.OtpCode;
import com.example.authservice.entity.User;
import com.example.authservice.repository.OtpRepository;
import com.example.authservice.repository.UserRepository;
import com.example.authservice.util.JwtUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final OtpRepository otpRepo;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepo, OtpRepository otpRepo, JwtUtil jwtUtil) {
        this.userRepo = userRepo;
        this.otpRepo = otpRepo;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public User register(String email, String phone, String fullName, String nationalIdHash) {
        User user = new User(email, phone, fullName, nationalIdHash);
        userRepo.save(user);
        sendOtp(user);
        return user;
    }

    public void sendOtp(User user) {
        String code = String.format("%06d", ThreadLocalRandom.current().nextInt(0, 1000000));
        Instant expires = Instant.now().plus(5, ChronoUnit.MINUTES);
        OtpCode otp = new OtpCode(user.getId(), code, expires);
        otpRepo.save(otp);
        // In production: push to Notification Service (SNS/SQS). Here we just log.
        System.out.println("[AUTH] OTP for user " + user.getId() + " -> " + code);
    }

    @Transactional
    public Optional<String> verifyOtp(UUID userId, String code) {
        Optional<OtpCode> otpOpt = otpRepo.findTopByUserIdOrderByExpiresAtDesc(userId);
        if (otpOpt.isEmpty()) return Optional.empty();
        OtpCode otp = otpOpt.get();
        if (otp.getExpiresAt().isBefore(Instant.now())) return Optional.empty();
        if (!otp.getCode().equals(code)) return Optional.empty();

        User user = userRepo.findById(userId).orElseThrow();
        user.setVerified(true);
        userRepo.save(user);
        String token = jwtUtil.generateToken(user.getId().toString(), Map.of("role", "VOTER"));
        return Optional.of(token);
    }
}
