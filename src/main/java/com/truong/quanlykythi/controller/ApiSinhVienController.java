package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/quan-ly/api/sinh-vien")
public class ApiSinhVienController {

    private final NguoiDungRepository nguoiDungRepository;

    public ApiSinhVienController(NguoiDungRepository nguoiDungRepository) {
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @GetMapping("/{query}")
    public ResponseEntity<?> layThongTinSinhVien(@PathVariable String query) {
        return nguoiDungRepository.findByMaNdAndVaiTro(query, NguoiDung.VaiTro.SINH_VIEN)
                .or(() -> nguoiDungRepository.findFirstByHoTenAndVaiTro(query, NguoiDung.VaiTro.SINH_VIEN))
                .map(nd -> {
                    Map<String, Object> data = new HashMap<>();
                    data.put("maSv", nd.getMaNd());
                    data.put("hoTen", nd.getHoTen());
                    data.put("email", nd.getEmail());
                    data.put("ngaySinh", nd.getNgaySinh());
                    data.put("lop", nd.getLop());
                    return ResponseEntity.ok(data);
                })
                .orElse(ResponseEntity.notFound().build());
    }
}

