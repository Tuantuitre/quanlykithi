package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.ThongBao;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.service.ThongBaoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/thong-bao")
public class ThongBaoRestController {

    private final ThongBaoService thongBaoService;
    private final NguoiDungRepository nguoiDungRepository;

    public ThongBaoRestController(ThongBaoService thongBaoService, NguoiDungRepository nguoiDungRepository) {
        this.thongBaoService = thongBaoService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    private Optional<NguoiDung> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return Optional.empty();
        }
        return nguoiDungRepository.findByEmail(auth.getName());
    }

    @GetMapping
    public ResponseEntity<?> layDanhSachThongBao() {
        Optional<NguoiDung> userOpt = getCurrentUser();
        if (userOpt.isEmpty()) return ResponseEntity.status(401).build();
        
        NguoiDung user = userOpt.get();
        List<ThongBao> ds = thongBaoService.layDanhSachMoiNhat(user.getId());
        long unreadCount = thongBaoService.demSoChuaDoc(user.getId());
        
        return ResponseEntity.ok(Map.of(
            "unreadCount", unreadCount,
            "notifications", ds
        ));
    }

    @PostMapping("/mark-read/{id}")
    public ResponseEntity<?> danhDauDaDoc(@PathVariable Long id) {
        Optional<NguoiDung> userOpt = getCurrentUser();
        if (userOpt.isEmpty()) return ResponseEntity.status(401).build();
        thongBaoService.danhDauDaDoc(id, userOpt.get().getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<?> danhDauTatCaDaDoc() {
        Optional<NguoiDung> userOpt = getCurrentUser();
        if (userOpt.isEmpty()) return ResponseEntity.status(401).build();
        
        thongBaoService.danhDauTatCaDaDoc(userOpt.get().getId());
        return ResponseEntity.ok().build();
    }
}

