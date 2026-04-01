package com.nuocsach.thongke.service;

import com.nuocsach.thongke.dto.KhachHangDoanhThu;
import com.nuocsach.thongke.dto.ThongKeResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

/**
 * LAYER: Service (Orchestration / Task Service)
 *
 * ThongKe Service KHÔNG có database riêng.
 * Thay vào đó, nó gọi sang:
 *   1. hoadon-service  → lấy danh sách hóa đơn theo kỳ
 *   2. khachhang-service → lấy tên khách hàng
 *
 * Flow: Controller → [ThongKeService] → (HTTP) → hoadon-service
 *                                      → (HTTP) → khachhang-service
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ThongKeService {

    private final RestTemplate restTemplate;

    @Value("${hoadon.service.url:http://localhost:8083}")
    private String hoadonUrl;

    @Value("${khachhang.service.url:http://localhost:8081}")
    private String khachhangUrl;

    @SuppressWarnings("unchecked")
    public ThongKeResponse thongKeDoanhThu(int tuThang, int tuNam, int denThang, int denNam) {
        // Bước 1: Gọi hoadon-service lấy danh sách hóa đơn theo kỳ
        String urlHD = String.format("%s/api/hoa-don/theo-ky?tuThang=%d&tuNam=%d&denThang=%d&denNam=%d",
                hoadonUrl, tuThang, tuNam, denThang, denNam);

        List<Map<String, Object>> dsHoaDon = new ArrayList<>();
        try {
            List<?> raw = restTemplate.getForObject(urlHD, List.class);
            if (raw != null) dsHoaDon = (List<Map<String, Object>>) raw;
        } catch (Exception e) {
            log.error("[ThongKe] Loi khi goi hoadon-service: {}", e.getMessage());
            return ThongKeResponse.empty();
        }

        if (dsHoaDon.isEmpty()) return ThongKeResponse.empty();

        // Bước 2: Nhóm hóa đơn theo khachHangId, cộng dồn doanh thu
        Map<Long, Double> mapDoanhThu = new LinkedHashMap<>();
        double tongDoanhThu = 0;

        for (Map<String, Object> hd : dsHoaDon) {
            Long   khId = Long.valueOf(hd.get("khachHangId").toString());
            double tien = Double.parseDouble(hd.get("tongTien").toString());
            mapDoanhThu.merge(khId, tien, Double::sum);
            tongDoanhThu += tien;
        }

        // Bước 3: Gọi khachhang-service lấy tên từng khách hàng
        final double tongFinal = tongDoanhThu;
        List<KhachHangDoanhThu> danhSach = mapDoanhThu.entrySet().stream()
                .map(e -> {
                    String ten = layTenKhachHang(e.getKey());
                    double phanTram = tongFinal > 0 ? e.getValue() / tongFinal * 100 : 0;
                    return new KhachHangDoanhThu(e.getKey(), ten, e.getValue(), phanTram);
                })
                // Sắp xếp giảm dần theo doanh thu
                .sorted(Comparator.comparingDouble(KhachHangDoanhThu::getDoanhThu).reversed())
                .collect(Collectors.toList());

        double dtTB = danhSach.isEmpty() ? 0 : tongDoanhThu / danhSach.size();

        log.info("[ThongKe] Ky {}/{} -> {}/{}: tongDT={}, soKH={}",
                tuThang, tuNam, denThang, denNam, tongDoanhThu, danhSach.size());

        return new ThongKeResponse(tongDoanhThu, danhSach.size(),
                dsHoaDon.size(), dtTB, danhSach);
    }

    /** Gọi khachhang-service lấy tên, fallback nếu lỗi */
    @SuppressWarnings("unchecked")
    private String layTenKhachHang(Long khachHangId) {
        try {
            Map<String, Object> res = restTemplate.getForObject(
                    khachhangUrl + "/api/khach-hang/" + khachHangId, Map.class);
            if (res != null && res.containsKey("data")) {
                Map<String, Object> data = (Map<String, Object>) res.get("data");
                return data.getOrDefault("hoTen", "KH #" + khachHangId).toString();
            }
        } catch (Exception e) {
            log.warn("[ThongKe] Khong lay duoc ten KH {}: {}", khachHangId, e.getMessage());
        }
        return "Khach hang #" + khachHangId;
    }
}
