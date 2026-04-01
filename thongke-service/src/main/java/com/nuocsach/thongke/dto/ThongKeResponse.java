package com.nuocsach.thongke.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/** Response tổng hợp thống kê doanh thu theo kỳ */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ThongKeResponse {
    private double tongDoanhThu;
    private int    soKhachHang;
    private int    tongHoaDon;
    private double doanhThuTrungBinh;
    private List<KhachHangDoanhThu> danhSach;  // xếp hạng giảm dần

    public static ThongKeResponse empty() {
        return new ThongKeResponse(0, 0, 0, 0, List.of());
    }
}
