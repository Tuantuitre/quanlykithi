package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.GiangVienDTO;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class GiangVienService {

    private final GiangVienRepository giangVienRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public GiangVienService(GiangVienRepository giangVienRepository, NguoiDungRepository nguoiDungRepository) {
        this.giangVienRepository = giangVienRepository;
        this.nguoiDungRepository = nguoiDungRepository;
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

        giangVien.setMaGv(dto.getMaGv());
        giangVien.setHoTen(dto.getHoTen());
        giangVien.setKhoa(dto.getKhoa());
        giangVien.setMonGiangDayChinh(dto.getMonGiangDayChinh());

        if (dto.getNguoiDungId() != null) {
            NguoiDung nd = nguoiDungRepository.findById(dto.getNguoiDungId())
                    .orElseThrow(() -> new BusinessException("Không tìm thấy người dùng với ID: " + dto.getNguoiDungId()));
            if (nd.getVaiTro() != NguoiDung.VaiTro.GIANG_VIEN) {
                throw new BusinessException("Người dùng được chọn không phải là Giảng viên.");
            }
            giangVien.setNguoiDung(nd);
        } else {
            giangVien.setNguoiDung(null);
        }

        giangVienRepository.save(giangVien);
    }

    public void delete(Long id) {
        GiangVien giangVien = findById(id);
        // Có thể thêm kiểm tra xem giảng viên có đang được phân công coi thi không
        // boolean isAssigned = phanCongCoiThiRepository.existsByGiangVienId(id);
        // ...
        
        giangVienRepository.delete(giangVien);
    }
}
