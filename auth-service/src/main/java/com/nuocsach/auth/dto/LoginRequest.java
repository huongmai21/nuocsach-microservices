package com.nuocsach.auth.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** DTO nhận username + password từ client */
@Data
public class LoginRequest {
    @NotBlank(message = "Username khong duoc de trong")
    private String username;
    @NotBlank(message = "Password khong duoc de trong")
    private String password;
}
