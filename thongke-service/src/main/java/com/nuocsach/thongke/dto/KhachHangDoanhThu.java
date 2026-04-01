package com.nuocsach.thongke.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Doanh thu của 1 khách hàng trong kỳ thống kê */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class KhachHangDoanhThu {
    private Long   khachHangId;
    private String tenKhachHang;
    private double doanhThu;
    private double phanTram;    // % so với tổng
}
