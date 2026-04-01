package com.nuocsach.khachhang.controller;

import com.nuocsach.khachhang.dto.ApiResponse;
import com.nuocsach.khachhang.dto.CanHoRequest;
import com.nuocsach.khachhang.entity.CanHo;
import com.nuocsach.khachhang.service.CanHoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * LAYER: Controller
 * Flow: [Controller] → Service → Repository → DB
 */
@RestController
@RequestMapping("/api/can-ho")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CanHoController {

    private final CanHoService service;

    @GetMapping
    public ResponseEntity<List<CanHo>> layDanhSach(
            @RequestParam(required = false) CanHo.TrangThai trangThai,
            @RequestParam(required = false) Long khachHangId) {
        if (khachHangId != null) return ResponseEntity.ok(service.layTheoKhachHang(khachHangId));
        if (trangThai   != null) return ResponseEntity.ok(service.layTheoTrangThai(trangThai));
        return ResponseEntity.ok(service.layTatCa());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CanHo>> timTheoId(@PathVariable Long id) {
        return service.timTheoId(id)
                .map(ch -> ResponseEntity.ok(ApiResponse.ok(ch)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Khong tim thay can ho ID=" + id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CanHo>> them(@Valid @RequestBody CanHoRequest req) {
        ApiResponse<CanHo> res = service.them(req);
        return res.isSuccess()
                ? ResponseEntity.status(HttpStatus.CREATED).body(res)
                : ResponseEntity.badRequest().body(res);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CanHo>> capNhat(
            @PathVariable Long id, @Valid @RequestBody CanHoRequest req) {
        ApiResponse<CanHo> res = service.capNhat(id, req);
        return res.isSuccess() ? ResponseEntity.ok(res) : ResponseEntity.badRequest().body(res);
    }

    // Endpoint nội bộ: hoadon-service gọi sau khi lập HĐ thành công
    @PatchMapping("/{id}/chi-so")
    public ResponseEntity<ApiResponse<CanHo>> capNhatChiSo(
            @PathVariable Long id, @RequestBody Map<String, Integer> body) {
        return ResponseEntity.ok(service.capNhatChiSo(id, body.getOrDefault("chiSoMoi", 0)));
    }
}
