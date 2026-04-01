// ======== repository/CanHoRepository.java ========
package com.nuocsach.khachhang.repository;

import com.nuocsach.khachhang.entity.CanHo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/** LAYER: Repository – chỉ giao tiếp DB, không có logic */
@Repository
public interface CanHoRepository extends JpaRepository<CanHo, Long> {
    boolean existsByMaCanHo(String maCanHo);
    boolean existsByMaCanHoAndIdNot(String maCanHo, Long id);
    Optional<CanHo> findByMaCanHo(String maCanHo);
    List<CanHo> findByKhachHangId(Long khachHangId);
    List<CanHo> findByTrangThai(CanHo.TrangThai trangThai);
    List<CanHo> findByKhachHangIdAndTrangThai(Long khachHangId, CanHo.TrangThai trangThai);
}
