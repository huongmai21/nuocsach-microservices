package com.nuocsach.khachhang.dto;

import com.nuocsach.khachhang.entity.CanHo;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CanHoRequest {
    @NotBlank(message = "Ma can ho khong duoc de trong") private String maCanHo;
    @NotBlank(message = "Dia chi khong duoc de trong")   private String diaChi;
    @NotNull(message = "Khach hang ID khong duoc null")  private Long khachHangId;
    private CanHo.LoaiDichVu loaiDichVu = CanHo.LoaiDichVu.HO_GIA_DINH;
    private CanHo.TrangThai  trangThai  = CanHo.TrangThai.DANG_SU_DUNG;
    @Min(0) private Integer chiSoHienTai = 0;
}
