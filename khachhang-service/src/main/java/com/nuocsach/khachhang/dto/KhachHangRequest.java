package com.nuocsach.khachhang.dto;

import com.nuocsach.khachhang.entity.KhachHang;
import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO nhận dữ liệu từ Client (request body).
 * Tách riêng khỏi Entity để không lộ cấu trúc DB.
 */
@Data
public class KhachHangRequest {

    @NotBlank(message = "Ho ten khong duoc de trong")
    @Size(max = 100)
    private String hoTen;

    @NotBlank(message = "CCCD khong duoc de trong")
    @Pattern(regexp = "^\\d{12}$", message = "CCCD phai co dung 12 chu so")
    private String cccd;

    @Size(max = 255)
    private String diaChi;

    @Pattern(regexp = "^(0[35789])\\d{8}$", message = "So dien thoai khong hop le")
    private String sdt;

    @Email(message = "Email khong hop le")
    private String email;

    private KhachHang.TrangThai trangThai = KhachHang.TrangThai.HOAT_DONG;
}
