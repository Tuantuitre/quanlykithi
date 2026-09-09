package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
public class DebugController {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;

    public DebugController(NguoiDungRepository nguoiDungRepository, PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/api/debug-auth")
    public Map<String, Object> debugAuth() {
        Map<String, Object> result = new HashMap<>();
        
        Optional<NguoiDung> adminEaut = nguoiDungRepository.findByEmail("admin@eaut.edu.vn");
        Optional<NguoiDung> adminTruong = nguoiDungRepository.findByEmail("admin@truong.edu.vn");
        
        result.put("hash_cua_123456", passwordEncoder.encode("123456"));
        
        if (adminEaut.isPresent()) {
            result.put("admin_eaut_hash_trong_db", adminEaut.get().getMatKhau());
            result.put("admin_eaut_match_123456", passwordEncoder.matches("123456", adminEaut.get().getMatKhau()));
        } else {
            result.put("admin_eaut_ton_tai", false);
        }
        
        if (adminTruong.isPresent()) {
            result.put("admin_truong_hash_trong_db", adminTruong.get().getMatKhau());
            result.put("admin_truong_match_123456", passwordEncoder.matches("123456", adminTruong.get().getMatKhau()));
        } else {
            result.put("admin_truong_ton_tai", false);
        }
        
        return result;
    }
}

