package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.QuanLyTaiKhoanDTO;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Phân quyền tài khoản (/admin/tai-khoan) — mục 1.2 ke-hoach-mo-rong-dot-2.md. Màn hình
 * này CHỈ tạo/sửa trực tiếp tài khoản vai trò QUAN_LY. Tài khoản GIANG_VIEN vẫn được tạo
 * kèm hồ sơ giảng viên ở /quan-ly/giang-vien (GiangVienService) để tránh tạo tài khoản
 * GIANG_VIEN "mồ côi" không có hồ sơ giảng viên đi kèm — ở đây Admin chỉ khoá/mở
 * khoá/xoá các tài khoản đó cho mục đích giám sát.
 */
@Service
@Transactional
public class TaiKhoanService {

    private final NguoiDungRepository nguoiDungRepository;
    private final KhoaRepository khoaRepository;
    private final PasswordEncoder passwordEncoder;

    public TaiKhoanService(NguoiDungRepository nguoiDungRepository, KhoaRepository khoaRepository,
                            PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.khoaRepository = khoaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public Page<NguoiDung> findAll(Pageable pageable) {
        return nguoiDungRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    @Transactional(readOnly = true)
    public Page<NguoiDung> findByVaiTro(NguoiDung.VaiTro vaiTro, Pageable pageable) {
        return nguoiDungRepository.findByVaiTroOrderByCreatedAtDesc(vaiTro, pageable);
    }

    @Transactional(readOnly = true)
    public NguoiDung findById(Long id) {
        return nguoiDungRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Tài khoản không tồn tại (id=" + id + ")."));
    }

    public NguoiDung saveQuanLy(QuanLyTaiKhoanDTO dto) {
        NguoiDung nguoiDung;
        if (dto.getId() != null) {
            nguoiDung = findById(dto.getId());
            if (nguoiDung.getVaiTro() != NguoiDung.VaiTro.QUAN_LY) {
                throw new BusinessException("Chỉ có thể sửa tài khoản vai trò Quản lý ở màn này.");
            }
            if (nguoiDungRepository.existsByEmailAndIdNot(dto.getEmail(), dto.getId())) {
                throw new BusinessException("Email '" + dto.getEmail() + "' đã được dùng bởi tài khoản khác.");
            }
        } else {
            nguoiDung = new NguoiDung();
            nguoiDung.setVaiTro(NguoiDung.VaiTro.QUAN_LY);
            nguoiDung.setKichHoat(true);
            if (nguoiDungRepository.existsByEmail(dto.getEmail())) {
                throw new BusinessException("Email '" + dto.getEmail() + "' đã được dùng bởi tài khoản khác.");
            }
            if (dto.getMatKhau() == null || dto.getMatKhau().isBlank()) {
                throw new BusinessException("Vui lòng nhập mật khẩu cho tài khoản mới.");
            }
        }

        Khoa khoa = khoaRepository.findById(dto.getKhoaId())
                .orElseThrow(() -> new BusinessException("Khoa không tồn tại."));

        nguoiDung.setHoTen(dto.getHoTen());
        nguoiDung.setEmail(dto.getEmail());
        nguoiDung.setChucVuQuanLy(dto.getChucVuQuanLy());
        nguoiDung.setKhoa(khoa);
        if (dto.getMatKhau() != null && !dto.getMatKhau().isBlank()) {
            kiemTraDoManhMatKhau(dto.getMatKhau());
            nguoiDung.setMatKhau(passwordEncoder.encode(dto.getMatKhau()));
        }

        return nguoiDungRepository.save(nguoiDung);
    }

    /** Bật/tắt đăng nhập cho 1 tài khoản. Không áp dụng cho ADMIN (tự bảo vệ khỏi tự khoá hệ thống). */
    public NguoiDung toggleKichHoat(Long id) {
        NguoiDung nguoiDung = findById(id);
        if (nguoiDung.getVaiTro() == NguoiDung.VaiTro.ADMIN) {
            throw new BusinessException("Không thể khoá/mở khoá tài khoản Admin ở màn này.");
        }
        nguoiDung.setKichHoat(!nguoiDung.isKichHoat());
        return nguoiDungRepository.save(nguoiDung);
    }

    /** Xoá tài khoản QUAN_LY hoặc SINH_VIEN. Tài khoản GIANG_VIEN cần xoá qua Hồ sơ giảng viên (cascade hồ sơ). */
    public void deleteById(Long id) {
        NguoiDung nguoiDung = findById(id);
        if (nguoiDung.getVaiTro() == NguoiDung.VaiTro.ADMIN) {
            throw new BusinessException("Không thể xoá tài khoản Admin ở màn này.");
        }
        if (nguoiDung.getVaiTro() == NguoiDung.VaiTro.GIANG_VIEN) {
            throw new BusinessException("Tài khoản Giảng viên cần được xoá ở màn Hồ sơ giảng viên.");
        }
        nguoiDungRepository.delete(nguoiDung);
    }

    private void kiemTraDoManhMatKhau(String matKhau) {
        if (!matKhau.matches("^(?=.*[A-Z])(?=.*\\d).{8,}$")) {
            throw new BusinessException("Mật khẩu phải có ít nhất 8 ký tự, gồm ít nhất 1 chữ hoa và 1 chữ số!");
        }
    }
}
