package com.nuocsach.hoadon.controller;

import com.nuocsach.hoadon.dto.ApiResponse;
import com.nuocsach.hoadon.dto.HoaDonRequest;
import com.nuocsach.hoadon.dto.TinhTienResult;
import com.nuocsach.hoadon.entity.HoaDon;
import com.nuocsach.hoadon.service.HoaDonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * LAYER: Controller (HTTP/REST)
 * Flow: [Controller] → Service → Repository → DB
 */
@RestController
@RequestMapping("/api/hoa-don")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class HoaDonController {

    private final HoaDonService service;

    // POST /api/hoa-don → Tạo hóa đơn mới
    @PostMapping
    public ResponseEntity<ApiResponse<HoaDon>> taoHoaDon(
            @Valid @RequestBody HoaDonRequest req) {
        ApiResponse<HoaDon> res = service.taoHoaDon(req);
        return res.isSuccess()
                ? ResponseEntity.status(HttpStatus.CREATED).body(res)
                : ResponseEntity.badRequest().body(res);
    }

    // GET /api/hoa-don/theo-ky?tuThang=1&tuNam=2026&denThang=3&denNam=2026
    @GetMapping("/theo-ky")
    public ResponseEntity<List<HoaDon>> layTheoKy(
            @RequestParam(defaultValue = "1")    int tuThang,
            @RequestParam(defaultValue = "2026") int tuNam,
            @RequestParam(defaultValue = "12")   int denThang,
            @RequestParam(defaultValue = "2026") int denNam) {
        return ResponseEntity.ok(service.layTheoKy(tuThang, tuNam, denThang, denNam));
    }

    // GET /api/hoa-don/can-ho/{id} → HĐ theo căn hộ
    @GetMapping("/can-ho/{canHoId}")
    public ResponseEntity<List<HoaDon>> layTheoCanHo(@PathVariable Long canHoId) {
        return ResponseEntity.ok(service.layTheoCanHo(canHoId));
    }

    // GET /api/hoa-don/can-ho/{id}/gan-nhat → Hóa đơn gần nhất (lấy chỉ số cũ)
    @GetMapping("/can-ho/{canHoId}/gan-nhat")
    public ResponseEntity<ApiResponse<HoaDon>> layGanNhat(@PathVariable Long canHoId) {
        return service.layGanNhat(canHoId)
                .map(hd -> ResponseEntity.ok(ApiResponse.ok(hd)))
                .orElse(ResponseEntity.ok(ApiResponse.error("Chua co hoa don nao")));
    }

    // GET /api/hoa-don/xem-truoc?tieuThu=78&loaiDichVu=HO_GIA_DINH → Preview tiền
    @GetMapping("/xem-truoc")
    public ResponseEntity<TinhTienResult> xemTruoc(
            @RequestParam int    tieuThu,
            @RequestParam String loaiDichVu) {
        return ResponseEntity.ok(service.xemTruoc(tieuThu, loaiDichVu));
    }
}
