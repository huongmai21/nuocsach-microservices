package com.nuocsach.hoadon.service;

import com.nuocsach.hoadon.dto.ApiResponse;
import com.nuocsach.hoadon.dto.HoaDonRequest;
import com.nuocsach.hoadon.dto.TinhTienResult;
import com.nuocsach.hoadon.entity.HoaDon;
import com.nuocsach.hoadon.repository.HoaDonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * LAYER: Service (Business Logic)
 * Flow: Controller → [Service] → Repository → Database
 *
 * Ngoài ra còn gọi sang canho-service (inter-service) để cập nhật chỉ số
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class HoaDonService {

    private final HoaDonRepository  repository;
    private final TinhTienService    tinhTienService;   // ← inject service phụ
    private final RestTemplate       restTemplate;

    @Value("${canho.service.url:http://localhost:8082}")
    private String canhoServiceUrl;

    // ─── READ ──────────────────────────────────────────────────

    public List<HoaDon> layTheoKy(int tuThang, int tuNam, int denThang, int denNam) {
        return repository.findByKy(tuThang, tuNam, denThang, denNam);
    }

    public List<HoaDon> layTheoCanHo(Long canHoId) {
        return repository.findByCanHoId(canHoId);
    }

    public Optional<HoaDon> layGanNhat(Long canHoId) {
        return repository.findTopByCanHoIdOrderByNamDescThangDesc(canHoId);
    }

    /** Xem trước tính tiền – không lưu DB */
    public TinhTienResult xemTruoc(int tieuThu, String loaiDichVu) {
        return tinhTienService.tinh(tieuThu, loaiDichVu);
    }

    // ─── WRITE ─────────────────────────────────────────────────

    @Transactional
    public ApiResponse<HoaDon> taoHoaDon(HoaDonRequest req) {
        // Business validate
        if (req.getChiSoMoi() <= req.getChiSoCu()) {
            return ApiResponse.error("Chi so moi phai lon hon chi so cu");
        }
        if (repository.existsByCanHoIdAndThangAndNam(req.getCanHoId(), req.getThang(), req.getNam())) {
            return ApiResponse.error(String.format(
                "Can ho %d da co hoa don thang %d/%d", req.getCanHoId(), req.getThang(), req.getNam()));
        }

        // Tính tiền qua TinhTienService (Strategy Pattern)
        int tieuThu = req.getChiSoMoi() - req.getChiSoCu();
        TinhTienResult ket = tinhTienService.tinh(tieuThu, req.getLoaiDichVu());

        // Tạo entity
        HoaDon hd = new HoaDon();
        hd.setCanHoId(req.getCanHoId());
        hd.setKhachHangId(req.getKhachHangId());
        hd.setThang(req.getThang());
        hd.setNam(req.getNam());
        hd.setChiSoCu(req.getChiSoCu());
        hd.setChiSoMoi(req.getChiSoMoi());
        hd.setTieuThu(ket.getTieuThu());
        hd.setLoaiDichVu(req.getLoaiDichVu());
        hd.setTienGoc(ket.getTienGoc());
        hd.setVat(ket.getVat());
        hd.setTongTien(ket.getTongTien());

        HoaDon saved = repository.save(hd);
        log.info("[HoaDon] Tao HĐ canHo={} thang={}/{} tieuThu={}m3 tong={}",
            saved.getCanHoId(), saved.getThang(), saved.getNam(),
            saved.getTieuThu(), saved.getTongTien());

        // Cập nhật chỉ số căn hộ (inter-service call sang canho-service)
        capNhatChiSoCanHo(req.getCanHoId(), req.getChiSoMoi());

        return ApiResponse.ok("Lap hoa don thanh cong", saved);
    }

    // Inter-service: gọi canho-service cập nhật chỉ số
    private void capNhatChiSoCanHo(Long canHoId, int chiSoMoi) {
        try {
            String url = canhoServiceUrl + "/api/can-ho/" + canHoId + "/chi-so";
            restTemplate.patchForObject(url, Map.of("chiSoMoi", chiSoMoi), Void.class);
            log.info("[HoaDon] Da cap nhat chi so canHo={} -> {}", canHoId, chiSoMoi);
        } catch (Exception e) {
            // Không làm lỗi cả giao dịch nếu cập nhật chỉ số thất bại
            log.warn("[HoaDon] Khong the cap nhat chi so canHo={}: {}", canHoId, e.getMessage());
        }
    }
}
