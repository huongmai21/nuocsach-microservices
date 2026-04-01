package com.nuocsach.hoadon.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho Hóa đơn nước trong DB db_hoadon
 */
@Entity
@Table(name = "hoa_don",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"can_ho_id","thang","nam"},
        name = "uk_hoadon_canh_thang_nam"
    )
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class HoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "can_ho_id", nullable = false)
    private Long canHoId;

    @NotNull
    @Column(name = "khach_hang_id", nullable = false)
    private Long khachHangId;

    @Min(1) @Max(12)
    @Column(name = "thang", nullable = false)
    private Integer thang;

    @Min(2000)
    @Column(name = "nam", nullable = false)
    private Integer nam;

    @Min(0)
    @Column(name = "chi_so_cu", nullable = false)
    private Integer chiSoCu;

    @Min(1)
    @Column(name = "chi_so_moi", nullable = false)
    private Integer chiSoMoi;

    @Column(name = "tieu_thu")
    private Integer tieuThu;           // = chiSoMoi - chiSoCu (tự tính)

    @Column(name = "loai_dich_vu", nullable = false, length = 20)
    private String loaiDichVu;         // HO_GIA_DINH | DOANH_NGHIEP | CO_QUAN

    @Column(name = "tien_goc")
    private Double tienGoc;

    @Column(name = "vat")
    private Double vat;

    @Column(name = "tong_tien")
    private Double tongTien;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 20)
    private TrangThai trangThai = TrangThai.CHUA_THANH_TOAN;

    @Column(name = "ngay_lap", nullable = false, updatable = false)
    private LocalDateTime ngayLap;

    @PrePersist
    protected void onCreate() { ngayLap = LocalDateTime.now(); }

    public enum TrangThai { CHUA_THANH_TOAN, DA_THANH_TOAN }
}
