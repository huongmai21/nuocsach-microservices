package com.nuocsach.khachhang.service;

import com.nuocsach.khachhang.dto.ApiResponse;
import com.nuocsach.khachhang.dto.CanHoRequest;
import com.nuocsach.khachhang.entity.CanHo;
import com.nuocsach.khachhang.repository.CanHoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * LAYER: Service (Business Logic)
 * Flow: Controller → [Service] → Repository → Database
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CanHoService {

    private final CanHoRepository repository;

    public List<CanHo> layTatCa() { return repository.findAll(); }

    public List<CanHo> layTheoTrangThai(CanHo.TrangThai tt) {
        return repository.findByTrangThai(tt);
    }

    public List<CanHo> layTheoKhachHang(Long khachHangId) {
        return repository.findByKhachHangId(khachHangId);
    }

    public Optional<CanHo> timTheoId(Long id) { return repository.findById(id); }

    @Transactional
    public ApiResponse<CanHo> them(CanHoRequest req) {
        if (repository.existsByMaCanHo(req.getMaCanHo())) {
            return ApiResponse.error("Ma can ho " + req.getMaCanHo() + " da ton tai");
        }
        CanHo entity = mapToEntity(new CanHo(), req);
        CanHo saved = repository.save(entity);
        log.info("[CanHo] Them moi: {} - KH={}", saved.getMaCanHo(), saved.getKhachHangId());
        return ApiResponse.ok("Them can ho thanh cong", saved);
    }

    @Transactional
    public ApiResponse<CanHo> capNhat(Long id, CanHoRequest req) {
        Optional<CanHo> opt = repository.findById(id);
        if (opt.isEmpty()) return ApiResponse.error("Khong tim thay can ho ID=" + id);

        if (!opt.get().getMaCanHo().equals(req.getMaCanHo())
                && repository.existsByMaCanHoAndIdNot(req.getMaCanHo(), id)) {
            return ApiResponse.error("Ma can ho " + req.getMaCanHo() + " da duoc su dung");
        }
        CanHo updated = repository.save(mapToEntity(opt.get(), req));
        return ApiResponse.ok("Cap nhat thanh cong", updated);
    }

    // Cập nhật chỉ số sau khi lập hóa đơn (được gọi từ hoadon-service)
    @Transactional
    public ApiResponse<CanHo> capNhatChiSo(Long id, int chiSoMoi) {
        Optional<CanHo> opt = repository.findById(id);
        if (opt.isEmpty()) return ApiResponse.error("Khong tim thay can ho ID=" + id);
        opt.get().setChiSoHienTai(chiSoMoi);
        return ApiResponse.ok("Cap nhat chi so thanh cong", repository.save(opt.get()));
    }

    private CanHo mapToEntity(CanHo entity, CanHoRequest req) {
        entity.setMaCanHo(req.getMaCanHo().trim().toUpperCase());
        entity.setDiaChi(req.getDiaChi().trim());
        entity.setKhachHangId(req.getKhachHangId());
        entity.setLoaiDichVu(req.getLoaiDichVu());
        entity.setChiSoHienTai(req.getChiSoHienTai() != null ? req.getChiSoHienTai() : 0);
        if (req.getTrangThai() != null) entity.setTrangThai(req.getTrangThai());
        return entity;
    }
}
