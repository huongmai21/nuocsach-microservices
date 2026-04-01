package com.nuocsach.auth.controller;

import com.nuocsach.auth.dto.LoginRequest;
import com.nuocsach.auth.dto.LoginResponse;
import com.nuocsach.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * LAYER: Controller
 * Flow: [AuthController] → AuthService → UserRepository → db_auth
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService service;

    /** POST /api/auth/login – Đăng nhập, trả về JWT */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest req) {
        LoginResponse res = service.login(req);
        return res.isSuccess()
                ? ResponseEntity.ok(res)
                : ResponseEntity.status(401).body(res);
    }

    /** POST /api/auth/validate – Xác thực token (nội bộ) */
    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validate(
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(service.validateToken(body.getOrDefault("token", "")));
    }

    /** GET /api/auth/health */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "auth-service"));
    }
}
