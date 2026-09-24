package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.GiangVienDTO;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GiangVienService {

    private final GiangVienRepository giangVienRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final KhoaRepository khoaRepository;
    private final PasswordEncoder passwordEncoder;

    public GiangVienService(GiangVienRepository giangVienRepository, NguoiDungRepository nguoiDungRepository,
                             KhoaRepository khoaRepository, PasswordEncoder passwordEncoder) {
        this.giangVienRepository = giangVienRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.khoaRepository = khoaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Page<GiangVien> findAll(Pageable pageable) {
        return giangVienRepository.findAll(pageable);
    }

    public GiangVien findById(Long id) {
        return giangVienRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy giảng viên với ID: " + id));
    }

    public void save(GiangVienDTO dto) {
        if (dto.getId() == null && giangVienRepository.existsByMaGv(dto.getMaGv())) {
            throw new BusinessException("Mã giảng viên đã tồn tại: " + dto.getMaGv());
        }
        if (dto.getId() != null && giangVienRepository.existsByMaGvAndIdNot(dto.getMaGv(), dto.getId())) {
            throw new BusinessException("Mã giảng viên đã tồn tại: " + dto.getMaGv());
        }

        GiangVien giangVien;
        if (dto.getId() != null) {
            giangVien = findById(dto.getId());
        } else {
            giangVien = new GiangVien();
        }

        Khoa khoa = khoaRepository.findById(dto.getKhoaId())
                .orElseThrow(() -> new BusinessException("Khoa không tồn tại."));

        giangVien.setMaGv(dto.getMaGv());
        giangVien.setHoTen(dto.getHoTen());
        giangVien.setKhoa(khoa);
        giangVien.setMonGiangDayChinh(dto.getMonGiangDayChinh());

        if (dto.getId() == null) {
            // New GiangVien
            String email = dto.getEmail().trim();
            if (nguoiDungRepository.findByEmail(email).isPresent()) {
                throw new BusinessException("Email " + email + " đã tồn tại trong hệ thống người dùng!");
            }
            if (dto.getMatKhau() == null || dto.getMatKhau().isEmpty()) {
                throw new BusinessException("Mật khẩu không được để trống khi tạo mới");
            }
            kiemTraDoManhMatKhau(dto.getMatKhau());
            
            NguoiDung nguoiDung = new NguoiDung();
            nguoiDung.setMaNd(dto.getMaGv());
            nguoiDung.setHoTen(dto.getHoTen());
            nguoiDung.setEmail(email);
            nguoiDung.setMatKhau(passwordEncoder.encode(dto.getMatKhau()));
            nguoiDung.setVaiTro(NguoiDung.VaiTro.GIANG_VIEN);
            nguoiDung.setKichHoat(true);
            
            nguoiDungRepository.save(nguoiDung);
            giangVien.setNguoiDung(nguoiDung);
        } else {
            // Edit existing GiangVien -> update their account if provided
            NguoiDung nguoiDung = giangVien.getNguoiDung();
            if (nguoiDung != null) {
                String email = dto.getEmail().trim();
                // check duplicate email
                nguoiDungRepository.findByEmail(email).ifPresent(existing -> {
                    if (!existing.getId().equals(nguoiDung.getId())) {
                        throw new BusinessException("Email " + email + " đã được sử dụng bởi người dùng khác!");
                    }
                });
                
                nguoiDung.setEmail(email);
                nguoiDung.setHoTen(dto.getHoTen());
                nguoiDung.setMaNd(dto.getMaGv());
                
                if (dto.getMatKhau() != null && !dto.getMatKhau().isEmpty()) {
                    kiemTraDoManhMatKhau(dto.getMatKhau());
                    nguoiDung.setMatKhau(passwordEncoder.encode(dto.getMatKhau()));
                }
                
                nguoiDungRepository.save(nguoiDung);
            }
        }

        giangVienRepository.save(giangVien);
    }

    public void deleteById(Long id) {
        GiangVien gv = findById(id);
        if (gv.getNguoiDung() != null) {
            nguoiDungRepository.delete(gv.getNguoiDung());
        }
        giangVienRepository.deleteById(id);
    }

    private void kiemTraDoManhMatKhau(String matKhau) {
        if (!matKhau.matches("^(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            throw new BusinessException("Mật khẩu phải có ít nhất 8 ký tự, gồm ít nhất 1 chữ hoa và 1 chữ số!");
        }
    }
}