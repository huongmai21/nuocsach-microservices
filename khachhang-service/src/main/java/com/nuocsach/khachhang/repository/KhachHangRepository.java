package com.nuocsach.khachhang.repository;

import com.nuocsach.khachhang.entity.KhachHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * LAYER: Repository
 * Chịu trách nhiệm DUY NHẤT: giao tiếp với database db_khachhang
 * Không chứa business logic – chỉ truy vấn CRUD
 */
@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, Long> {

    // Kiểm tra CCCD đã tồn tại chưa
    boolean existsByCccd(String cccd);

    // Kiểm tra CCCD tồn tại nhưng khác ID (dùng khi cập nhật)
    boolean existsByCccdAndIdNot(String cccd, Long id);

    // Tìm theo CCCD (unique)
    Optional<KhachHang> findByCccd(String cccd);

    // Tìm kiếm theo tên (không phân biệt hoa thường)
    List<KhachHang> findByHoTenContainingIgnoreCase(String keyword);

    // Lọc theo trạng thái
    List<KhachHang> findByTrangThai(KhachHang.TrangThai trangThai);
}
