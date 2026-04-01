package com.nuocsach.hoadon.dto;
import lombok.*;
import java.time.LocalDateTime;

@Data @AllArgsConstructor @NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String  message;
    private T       data;
    private LocalDateTime timestamp = LocalDateTime.now();
    public static <T> ApiResponse<T> ok(T data)             { return new ApiResponse<>(true,"Thanh cong",data,LocalDateTime.now()); }
    public static <T> ApiResponse<T> ok(String msg, T data) { return new ApiResponse<>(true,msg,data,LocalDateTime.now()); }
    public static <T> ApiResponse<T> error(String msg)      { return new ApiResponse<>(false,msg,null,LocalDateTime.now()); }
}
