package com.nuocsach.hoadon.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Kết quả trả về từ TinhTienService (Strategy Pattern)
 */
@Data
@AllArgsConstructor
public class TinhTienResult {
    private int    tieuThu;    // m3
    private double tienGoc;   // VND
    private double vat;       // VND (10%)
    private double tongTien;  // VND
}
