package com.nuocsach.thongke.controller;

import com.nuocsach.thongke.dto.ThongKeResponse;
import com.nuocsach.thongke.service.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * LAYER: Controller
 * Flow: [Controller] → Service → (HTTP) → các service khác
 */
@RestController
@RequestMapping("/api/thong-ke")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ThongKeController {

    private final ThongKeService service;

    /**
     * GET /api/thong-ke/doanh-thu
     * ?tuThang=1&tuNam=2026&denThang=3&denNam=2026
     */
    @GetMapping("/doanh-thu")
    public ResponseEntity<ThongKeResponse> thongKeDoanhThu(
            @RequestParam(defaultValue = "1")    int tuThang,
            @RequestParam(defaultValue = "2026") int tuNam,
            @RequestParam(defaultValue = "12")   int denThang,
            @RequestParam(defaultValue = "2026") int denNam) {
        return ResponseEntity.ok(service.thongKeDoanhThu(tuThang, tuNam, denThang, denNam));
    }
}
