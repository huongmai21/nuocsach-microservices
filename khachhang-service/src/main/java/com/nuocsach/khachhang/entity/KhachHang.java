package com.nuocsach.khachhang.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho Khách hàng trong cơ sở dữ liệu db_khachhang
 * Mỗi khách hàng có thể có nhiều CanHo (1-N)
 */
@Entity
@Table(name = "khach_hang")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {})
public class KhachHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Ho ten khong duoc de trong")
    @Size(max = 100, message = "Ho ten toi da 100 ky tu")
    @Column(name = "ho_ten", nullable = false, length = 100)
    private String hoTen;

    @NotBlank(message = "CCCD khong duoc de trong")
    @Pattern(regexp = "^\\d{12}$", message = "CCCD phai co dung 12 chu so")
    @Column(name = "cccd", unique = true, nullable = false, length = 12)
    private String cccd;

    @Size(max = 255, message = "Dia chi toi da 255 ky tu")
    @Column(name = "dia_chi", length = 255)
    private String diaChi;

    @Pattern(regexp = "^(0[35789])\\d{8}$", message = "So dien thoai khong hop le")
    @Column(name = "sdt", length = 15)
    private String sdt;

    @Email(message = "Email khong hop le")
    @Column(name = "email", length = 100)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 20)
    private TrangThai trangThai = TrangThai.HOAT_DONG;

    @Column(name = "ngay_tao", nullable = false, updatable = false)
    private LocalDateTime ngayTao;

    @Column(name = "ngay_cap_nhat")
    private LocalDateTime ngayCapNhat;

    @PrePersist
    protected void onCreate() {
        ngayTao = LocalDateTime.now();
        ngayCapNhat = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        ngayCapNhat = LocalDateTime.now();
    }

    public enum TrangThai {
        HOAT_DONG,
        NGUNG_HOP_DONG
    }
}
