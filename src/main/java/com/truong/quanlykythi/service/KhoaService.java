package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KhoaDTO;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class KhoaService {

    private final KhoaRepository khoaRepository;
    private final GiangVienRepository giangVienRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public KhoaService(KhoaRepository khoaRepository, GiangVienRepository giangVienRepository,
                        ThiSinhRepository thiSinhRepository, NguoiDungRepository nguoiDungRepository) {
        this.khoaRepository = khoaRepository;
        this.giangVienRepository = giangVienRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Transactional(readOnly = true)
    public List<Khoa> findAll() {
        return khoaRepository.findAllByOrderByTenKhoaAsc();
    }

    @Transactional(readOnly = true)
    public Khoa findById(Long id) {
        return khoaRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Khoa không tồn tại (id=" + id + ")."));
    }

    public Khoa save(KhoaDTO dto) {
        Khoa khoa;
        if (dto.getId() != null) {
            khoa = findById(dto.getId());
            if (khoaRepository.existsByMaKhoaAndIdNot(dto.getMaKhoa(), dto.getId())) {
                throw new BusinessException("Mã khoa '" + dto.getMaKhoa() + "' đã tồn tại.");
            }
        } else {
            khoa = new Khoa();
            if (khoaRepository.existsByMaKhoa(dto.getMaKhoa())) {
                throw new BusinessException("Mã khoa '" + dto.getMaKhoa() + "' đã tồn tại.");
            }
        }
        khoa.setMaKhoa(dto.getMaKhoa());
        khoa.setTenKhoa(dto.getTenKhoa());
        return khoaRepository.save(khoa);
    }

    /**
     * Chặn xoá nếu còn Giảng viên/Thí sinh/Tài khoản QUAN_LY tham chiếu — cùng nguyên tắc
     * chặn xoá đang dùng ở KyThiController khi kỳ thi đã có thí sinh.
     */
    public void deleteById(Long id) {
        Khoa khoa = findById(id);
        long soGiangVien = giangVienRepository.countByKhoaId(id);
        if (soGiangVien > 0) {
            throw new BusinessException("Không thể xoá khoa '" + khoa.getTenKhoa() + "' vì còn " + soGiangVien
                    + " giảng viên thuộc khoa này.");
        }
        long soThiSinh = thiSinhRepository.countByKhoaId(id);
        if (soThiSinh > 0) {
            throw new BusinessException("Không thể xoá khoa '" + khoa.getTenKhoa() + "' vì còn " + soThiSinh
                    + " thí sinh thuộc khoa này.");
        }
        long soTaiKhoanQuanLy = nguoiDungRepository.countByKhoaId(id);
        if (soTaiKhoanQuanLy > 0) {
            throw new BusinessException("Không thể xoá khoa '" + khoa.getTenKhoa() + "' vì còn " + soTaiKhoanQuanLy
                    + " tài khoản Quản lý phụ trách khoa này.");
        }
        khoaRepository.delete(khoa);
    }
}
