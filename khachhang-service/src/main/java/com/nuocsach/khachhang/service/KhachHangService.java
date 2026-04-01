package com.nuocsach.khachhang.service;

import com.nuocsach.khachhang.dto.ApiResponse;
import com.nuocsach.khachhang.dto.KhachHangRequest;
import com.nuocsach.khachhang.entity.KhachHang;
import com.nuocsach.khachhang.repository.KhachHangRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * LAYER: Service (Business Logic)
 *
 * Flow: Controller → [Service] → Repository → Database
 *
 * Chịu trách nhiệm:
 *  - Validate nghiệp vụ (CCCD trùng, dữ liệu hợp lệ)
 *  - Xử lý logic (chuẩn hóa dữ liệu, mapping DTO → Entity)
 *  - Gọi xuống Repository để truy vấn DB
 *  - KHÔNG xử lý HTTP request/response (việc của Controller)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class KhachHangService {

    private final KhachHangRepository repository;

    // ─── READ ──────────────────────────────────────────────────

    public List<KhachHang> layTatCa() {
        return repository.findAll();
    }

    public List<KhachHang> timKiem(String keyword) {
        if (keyword == null || keyword.isBlank()) return repository.findAll();
        return repository.findByHoTenContainingIgnoreCase(keyword.trim());
    }

    public Optional<KhachHang> timTheoId(Long id) {
        return repository.findById(id);
    }

    public boolean kiemTraCccd(String cccd) {
        return repository.existsByCccd(cccd);
    }

    // ─── WRITE ─────────────────────────────────────────────────

    @Transactional
    public ApiResponse<KhachHang> them(KhachHangRequest req) {
        // Business validate: CCCD không được trùng
        if (repository.existsByCccd(req.getCccd())) {
            log.warn("[KhachHang] CCCD {} da ton tai", req.getCccd());
            return ApiResponse.error("CCCD " + req.getCccd() + " da ton tai trong he thong");
        }

        // Mapping DTO → Entity + chuẩn hóa dữ liệu
        KhachHang entity = mapToEntity(new KhachHang(), req);

        KhachHang saved = repository.save(entity);
        log.info("[KhachHang] Da them moi: {} - CCCD={}", saved.getHoTen(), saved.getCccd());
        return ApiResponse.ok("Them khach hang thanh cong", saved);
    }

    @Transactional
    public ApiResponse<KhachHang> capNhat(Long id, KhachHangRequest req) {
        Optional<KhachHang> opt = repository.findById(id);
        if (opt.isEmpty()) {
            return ApiResponse.error("Khong tim thay khach hang voi ID: " + id);
        }

        // Business validate: nếu CCCD thay đổi thì không được trùng với người khác
        if (!opt.get().getCccd().equals(req.getCccd())
                && repository.existsByCccdAndIdNot(req.getCccd(), id)) {
            return ApiResponse.error("CCCD " + req.getCccd() + " da duoc su dung");
        }

        KhachHang entity = mapToEntity(opt.get(), req);
        KhachHang updated = repository.save(entity);
        log.info("[KhachHang] Da cap nhat ID={}", id);
        return ApiResponse.ok("Cap nhat thanh cong", updated);
    }

    @Transactional
    public ApiResponse<Void> xoa(Long id) {
        if (!repository.existsById(id)) {
            return ApiResponse.error("Khong tim thay khach hang voi ID: " + id);
        }
        repository.deleteById(id);
        log.info("[KhachHang] Da xoa ID={}", id);
        return ApiResponse.ok("Xoa khach hang thanh cong", null);
    }

    // ─── PRIVATE HELPERS ───────────────────────────────────────

    /** Mapping dữ liệu từ DTO vào Entity, chuẩn hóa dữ liệu */
    private KhachHang mapToEntity(KhachHang entity, KhachHangRequest req) {
        entity.setHoTen(req.getHoTen().trim());
        entity.setCccd(req.getCccd().trim());
        entity.setDiaChi(req.getDiaChi() != null ? req.getDiaChi().trim() : null);
        entity.setSdt(req.getSdt() != null ? req.getSdt().trim() : null);
        entity.setEmail(req.getEmail() != null ? req.getEmail().toLowerCase().trim() : null);
        entity.setTrangThai(req.getTrangThai() != null ? req.getTrangThai() : KhachHang.TrangThai.HOAT_DONG);
        return entity;
    }
}
