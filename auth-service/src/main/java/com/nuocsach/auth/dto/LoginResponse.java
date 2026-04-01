package com.nuocsach.auth.dto;
import lombok.*;

/** DTO trả về sau khi đăng nhập thành công / thất bại */
@Data @AllArgsConstructor @NoArgsConstructor
public class LoginResponse {
    private boolean success;
    private String  message;
    private String  token;
    private String  username;
    private String  fullName;
    private String  role;
    private Long    userId;

    public static LoginResponse ok(String token, String username, String fullName, String role, Long userId) {
        return new LoginResponse(true, "Dang nhap thanh cong", token, username, fullName, role, userId);
    }
    public static LoginResponse error(String message) {
        return new LoginResponse(false, message, null, null, null, null, null);
    }
}
