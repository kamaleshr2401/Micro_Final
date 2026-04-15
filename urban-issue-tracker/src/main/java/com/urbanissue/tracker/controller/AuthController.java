package com.urbanissue.tracker.controller;
 
import com.urbanissue.tracker.dto.request.ChangePasswordRequest;

import com.urbanissue.tracker.dto.request.LoginRequest;

import com.urbanissue.tracker.dto.request.RegisterRequest;

import com.urbanissue.tracker.dto.response.ApiResponse;

import com.urbanissue.tracker.dto.response.AuthResponse;

import com.urbanissue.tracker.service.EmailService;

import com.urbanissue.tracker.service.impl.AuthServiceImpl;

import com.urbanissue.tracker.util.SecurityUtils;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;

import org.springframework.mail.SimpleMailMessage;

import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
 
@RestController

@RequestMapping("/api/auth")

@Validated

public class AuthController {
 
    private final AuthServiceImpl authService;

    private final EmailService emailService;

    private final JavaMailSender mailSender;
 
    public AuthController(AuthServiceImpl authService,

                          EmailService emailService,

                          JavaMailSender mailSender) {

        this.authService  = authService;

        this.emailService = emailService;

        this.mailSender   = mailSender;

    }
 
    // ── REGISTER (Citizen self-registers) ────────────────────────

    @PostMapping("/register")

    public ResponseEntity<ApiResponse<AuthResponse>> register(

            @Valid @RequestBody RegisterRequest req) {

        AuthResponse response = authService.register(req);

        return ResponseEntity.ok(ApiResponse.success("Registered successfully", response));

    }
 
    // ── LOGIN (All roles) ─────────────────────────────────────────

    @PostMapping("/login")

    public ResponseEntity<ApiResponse<AuthResponse>> login(

            @Valid @RequestBody LoginRequest req) {

        AuthResponse response = authService.login(req);

        return ResponseEntity.ok(ApiResponse.success("Login successful", response));

    }
 
    // ── CHANGE PASSWORD (First login force + voluntary) ───────────

    @PostMapping("/change-password")

    public ResponseEntity<ApiResponse<Void>> changePassword(

            @Valid @RequestBody ChangePasswordRequest req) {

        authService.changePassword(SecurityUtils.getCurrentUserId(), req);

        return ResponseEntity.ok(ApiResponse.success("Password changed successfully", null));

    }
 
    // ── TEMPORARY SMTP TEST — DELETE AFTER CONFIRMING ────────────
 
    @GetMapping("/test-mail")

    public ResponseEntity<String> testMail() {

        try {

            SimpleMailMessage msg = new SimpleMailMessage();

            msg.setFrom("rkamalesh2401@gmail.com");

            msg.setTo("rkamalesh2401@gmail.com");

            msg.setSubject("Urban Tracker SMTP Test");

            msg.setText("If you see this, raw SMTP is working!");

            mailSender.send(msg);

            return ResponseEntity.ok("SUCCESS: Raw mail sent — check inbox!");

        } catch (Exception e) {

            return ResponseEntity.status(500)

                    .body("FAILED: " + e.getMessage());

        }

    }
 
    @GetMapping("/test-mail-service")

    public ResponseEntity<String> testMailService() {

        try {

            emailService.sendCredentials(

                "rkamalesh2401@gmail.com",

                "Test Engineer",

                "TempPass@999"

            );

            return ResponseEntity.ok("SUCCESS: sendCredentials() triggered — check inbox!");

        } catch (Exception e) {

            return ResponseEntity.status(500)

                    .body("FAILED: " + e.getMessage());

        }

    }


}
 