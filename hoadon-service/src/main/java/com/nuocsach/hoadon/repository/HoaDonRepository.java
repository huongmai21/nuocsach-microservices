package com.nuocsach.hoadon.repository;

import com.nuocsach.hoadon.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * LAYER: Repository – chỉ giao tiếp DB db_hoadon
 */
@Repository
public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {

    // Kiểm tra đã có hóa đơn tháng này chưa (unique per căn hộ)
    boolean existsByCanHoIdAndThangAndNam(Long canHoId, Integer thang, Integer nam);

    // Lấy hóa đơn gần nhất của căn hộ (để biết chỉ số cũ)
    Optional<HoaDon> findTopByCanHoIdOrderByNamDescThangDesc(Long canHoId);

    // Hóa đơn theo căn hộ
    List<HoaDon> findByCanHoId(Long canHoId);

    // Hóa đơn theo khách hàng
    List<HoaDon> findByKhachHangId(Long khachHangId);

    // Hóa đơn theo kỳ (từ tháng/năm đến tháng/năm) – dùng cho thống kê
    @Query("""
        SELECT h FROM HoaDon h
        WHERE (h.nam * 100 + h.thang) BETWEEN (:tuNam * 100 + :tuThang) AND (:denNam * 100 + :denThang)
        ORDER BY h.nam DESC, h.thang DESC
    """)
    List<HoaDon> findByKy(
        @Param("tuThang")  int tuThang,
        @Param("tuNam")    int tuNam,
        @Param("denThang") int denThang,
        @Param("denNam")   int denNam
    );
}
