package com.nuocsach.khachhang.controller;

import com.nuocsach.khachhang.dto.ApiResponse;
import com.nuocsach.khachhang.dto.KhachHangRequest;
import com.nuocsach.khachhang.entity.KhachHang;
import com.nuocsach.khachhang.service.KhachHangService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * LAYER: Controller (HTTP/REST)
 *
 * Flow: [Controller] → Service → Repository → Database
 *
 * Chịu trách nhiệm:
 *  - Nhận HTTP request từ Client / API Gateway
 *  - Validate input cơ bản (Bean Validation @Valid)
 *  - Gọi Service để xử lý nghiệp vụ
 *  - Trả về ResponseEntity với HTTP status code phù hợp
 *  - KHÔNG chứa business logic
 */
@RestController
@RequestMapping("/api/khach-hang")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class KhachHangController {

    private final KhachHangService service;  // ← Inject Service, không gọi thẳng Repository

    // GET /api/khach-hang           → Lấy tất cả
    // GET /api/khach-hang?search=   → Tìm kiếm theo tên
    @GetMapping
    public ResponseEntity<List<KhachHang>> layDanhSach(
            @RequestParam(required = false) String search) {
        List<KhachHang> result = (search != null && !search.isBlank())
                ? service.timKiem(search)
                : service.layTatCa();
        return ResponseEntity.ok(result);
    }

    // GET /api/khach-hang/{id} → Lấy theo ID
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<KhachHang>> layTheoId(@PathVariable Long id) {
        return service.timTheoId(id)
                .map(kh  -> ResponseEntity.ok(ApiResponse.ok(kh)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Khong tim thay khach hang ID=" + id)));
    }

    // POST /api/khach-hang → Thêm mới
    @PostMapping
    public ResponseEntity<ApiResponse<KhachHang>> them(
            @Valid @RequestBody KhachHangRequest req) {
        ApiResponse<KhachHang> res = service.them(req);
        return res.isSuccess()
                ? ResponseEntity.status(HttpStatus.CREATED).body(res)
                : ResponseEntity.badRequest().body(res);
    }

    // PUT /api/khach-hang/{id} → Cập nhật
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<KhachHang>> capNhat(
            @PathVariable Long id,
            @Valid @RequestBody KhachHangRequest req) {
        ApiResponse<KhachHang> res = service.capNhat(id, req);
        return res.isSuccess()
                ? ResponseEntity.ok(res)
                : ResponseEntity.badRequest().body(res);
    }

    // DELETE /api/khach-hang/{id} → Xóa
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> xoa(@PathVariable Long id) {
        ApiResponse<Void> res = service.xoa(id);
        return res.isSuccess()
                ? ResponseEntity.ok(res)
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body(res);
    }

    // GET /api/khach-hang/kiem-tra-cccd/{cccd} → Kiểm tra CCCD trùng
    @GetMapping("/kiem-tra-cccd/{cccd}")
    public ResponseEntity<Map<String, Object>> kiemTraCccd(@PathVariable String cccd) {
        boolean exists = service.kiemTraCccd(cccd);
        return ResponseEntity.ok(Map.of(
                "cccd",   cccd,
                "exists", exists,
                "message", exists ? "CCCD da ton tai" : "CCCD chua duoc su dung"
        ));
    }
}
