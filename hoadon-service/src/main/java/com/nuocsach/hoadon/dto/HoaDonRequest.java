package com.nuocsach.hoadon.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * DTO nhận dữ liệu khi lập hóa đơn từ Client
 */
@Data
public class HoaDonRequest {

    @NotNull(message = "Can ho ID khong duoc null")
    private Long canHoId;

    @NotNull(message = "Khach hang ID khong duoc null")
    private Long khachHangId;

    @Min(1) @Max(12)
    @NotNull(message = "Thang khong duoc null")
    private Integer thang;

    @NotNull(message = "Nam khong duoc null")
    @Min(value = 2000, message = "Nam khong hop le")
    private Integer nam;

    @NotNull(message = "Chi so cu khong duoc null")
    @Min(value = 0, message = "Chi so cu phai >= 0")
    private Integer chiSoCu;

    @NotNull(message = "Chi so moi khong duoc null")
    @Min(value = 1, message = "Chi so moi phai > 0")
    private Integer chiSoMoi;

    @NotBlank(message = "Loai dich vu khong duoc de trong")
    private String loaiDichVu;   // HO_GIA_DINH | DOANH_NGHIEP | CO_QUAN
}
