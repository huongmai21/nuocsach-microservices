package com.nuocsach.hoadon.service;

import com.nuocsach.hoadon.dto.TinhTienResult;
import org.springframework.stereotype.Service;

/**
 * LAYER: Service – Tính tiền nước theo bảng giá bậc thang
 *
 * Áp dụng Strategy Pattern:
 *  - Mỗi loại dịch vụ có cách tính khác nhau
 *  - Dễ thêm loại mới mà không sửa logic cũ (Open/Closed Principle)
 *
 * Bảng giá (theo quy định hiện hành):
 *  HO_GIA_DINH: bậc thang 4 mức
 *    ≤10 m3 : 5.973 đ/m3
 *    11-20  : 7.052 đ/m3
 *    21-30  : 8.699 đ/m3
 *    >30    : 15.929 đ/m3
 *  DOANH_NGHIEP: 9.955 đ/m3
 *  CO_QUAN     : 7.600 đ/m3
 *  VAT = 10% trên tiền gốc
 */
@Service
public class TinhTienService {

    private static final double VAT = 0.10;

    public TinhTienResult tinh(int tieuThu, String loaiDichVu) {
        double tienGoc = switch (loaiDichVu) {
            case "HO_GIA_DINH"  -> tinhHoGiaDinh(tieuThu);
            case "DOANH_NGHIEP" -> tieuThu * 9_955.0;
            case "CO_QUAN"      -> tieuThu * 7_600.0;
            default             -> tinhHoGiaDinh(tieuThu);
        };
        double vat      = Math.round(tienGoc * VAT);
        double tongTien = tienGoc + vat;
        return new TinhTienResult(tieuThu, tienGoc, vat, tongTien);
    }

    // Bậc thang 4 mức cho hộ gia đình
    private double tinhHoGiaDinh(int m3) {
        if (m3 <= 0) return 0;
        double total = 0;
        int bac1 = Math.min(m3, 10);        total += bac1 * 5_973.0; if (m3 <= 10) return total;
        int bac2 = Math.min(m3 - 10, 10);   total += bac2 * 7_052.0; if (m3 <= 20) return total;
        int bac3 = Math.min(m3 - 20, 10);   total += bac3 * 8_699.0; if (m3 <= 30) return total;
        total += (m3 - 30) * 15_929.0;
        return total;
    }
}
