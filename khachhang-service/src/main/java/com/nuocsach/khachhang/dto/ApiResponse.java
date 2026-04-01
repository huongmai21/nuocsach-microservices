package com.nuocsach.khachhang.dto;

import lombok.*;
import java.time.LocalDateTime;


@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiResponse<T> {

    private boolean success;
    private String  message;
    private T       data;
    private LocalDateTime timestamp = LocalDateTime.now();

    // ── Factory methods ──────────────────────────────────────────
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, "Thanh cong", data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> ok(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now());
    }

    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now());
    }
}
