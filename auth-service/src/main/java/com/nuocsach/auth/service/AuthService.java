package com.nuocsach.auth.service;

import com.nuocsach.auth.dto.LoginRequest;
import com.nuocsach.auth.dto.LoginResponse;
import com.nuocsach.auth.entity.User;
import com.nuocsach.auth.repository.UserRepository;
import com.nuocsach.auth.security.JwtUtil;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * LAYER: Service (Business Logic)
 * Flow: Controller → [AuthService] → UserRepository → db_auth
 *
 * Chịu trách nhiệm:
 *  - Xác thực username/password
 *  - Tạo JWT token nếu hợp lệ
 *  - Seed tài khoản mặc định khi khởi động
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository  userRepository;
    private final JwtUtil         jwtUtil;
    private final PasswordEncoder passwordEncoder;

    /**
     * Seed 3 tài khoản demo khi hệ thống khởi động lần đầu
     * Chỉ tạo nếu chưa tồn tại → idempotent
     */
    @PostConstruct
    public void seedDefaultUsers() {
        seed("admin",    "admin123",    "Quan tri vien",  "admin@nuocsach.vn",  User.Role.ADMIN);
        seed("quanly",   "quanly123",   "Nguyen Quan Ly", "ql@nuocsach.vn",     User.Role.QUAN_LY);
        seed("nhanvien", "nhanvien123", "Tran Nhan Vien", "nv@nuocsach.vn",     User.Role.NHAN_VIEN);
        log.info("[Auth] Default users seeded OK");
    }

    private void seed(String username, String rawPw, String fullName, String email, User.Role role) {
        if (!userRepository.existsByUsername(username)) {
            User u = new User();
            u.setUsername(username);
            u.setPassword(passwordEncoder.encode(rawPw));
            u.setFullName(fullName);
            u.setEmail(email);
            u.setRole(role);
            userRepository.save(u);
            log.info("[Auth] Created user: {} [{}]", username, role);
        }
    }

    /**
     * Xử lý đăng nhập
     * @return LoginResponse chứa JWT token nếu thành công
     */
    public LoginResponse login(LoginRequest req) {
        // Bước 1: Tìm user theo username (Repository)
        User user = userRepository.findByUsername(req.getUsername()).orElse(null);

        // Bước 2: Validate tồn tại
        if (user == null) {
            log.warn("[Auth] Login failed - user not found: {}", req.getUsername());
            return LoginResponse.error("Ten dang nhap hoac mat khau khong dung");
        }

        // Bước 3: Validate tài khoản active
        if (!user.isActive()) {
            return LoginResponse.error("Tai khoan da bi khoa. Lien he quan tri vien.");
        }

        // Bước 4: So sánh password (BCrypt)
        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            log.warn("[Auth] Login failed - wrong password: {}", req.getUsername());
            return LoginResponse.error("Ten dang nhap hoac mat khau khong dung");
        }

        // Bước 5: Tạo JWT token (JwtUtil)
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name(), user.getId());
        log.info("[Auth] Login success: {} [{}]", user.getUsername(), user.getRole());

        return LoginResponse.ok(token, user.getUsername(), user.getFullName(),
                                user.getRole().name(), user.getId());
    }

    /** Xác thực token – dùng cho validate endpoint */
    public Map<String, Object> validateToken(String token) {
        boolean valid = jwtUtil.validateToken(token);
        if (!valid) return Map.of("valid", false);
        return Map.of(
            "valid",    true,
            "username", jwtUtil.getUsername(token),
            "role",     jwtUtil.getRole(token)
        );
    }
}
