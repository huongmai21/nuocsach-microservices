// ======== entity/CanHo.java ========
package com.nuocsach.khachhang.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "can_ho")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CanHo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ma can ho khong duoc de trong")
    @Column(name = "ma_can_ho", unique = true, nullable = false, length = 20)
    private String maCanHo;

    @NotBlank(message = "Dia chi khong duoc de trong")
    @Column(name = "dia_chi", nullable = false, length = 255)
    private String diaChi;

    @NotNull(message = "Khach hang ID khong duoc de trong")
    @Column(name = "khach_hang_id", nullable = false)
    private Long khachHangId;

    @NotNull(message = "Loai dich vu khong duoc de trong")
    @Enumerated(EnumType.STRING)
    @Column(name = "loai_dich_vu", nullable = false, length = 20)
    private LoaiDichVu loaiDichVu = LoaiDichVu.HO_GIA_DINH;

    @Min(value = 0, message = "Chi so phai >= 0")
    @Column(name = "chi_so_hien_tai")
    private Integer chiSoHienTai = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 20)
    private TrangThai trangThai = TrangThai.DANG_SU_DUNG;

    @Column(name = "ngay_bat_dau")
    private LocalDate ngayBatDau = LocalDate.now();

    @Column(name = "ngay_tao", updatable = false)
    private LocalDateTime ngayTao;

    @PrePersist
    protected void onCreate() { ngayTao = LocalDateTime.now(); }

    public enum LoaiDichVu { HO_GIA_DINH, DOANH_NGHIEP, CO_QUAN }
    public enum TrangThai  { DANG_SU_DUNG, NGUNG_SU_DUNG }
}
