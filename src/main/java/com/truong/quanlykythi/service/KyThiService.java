package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KyThiDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.KyThiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@Transactional
public class KyThiService {

    private final KyThiRepository kyThiRepository;

    public KyThiService(KyThiRepository kyThiRepository) {
        this.kyThiRepository = kyThiRepository;
    }

    public Page<KyThi> findAll(Pageable pageable) {
        return kyThiRepository.findAll(pageable);
    }

    public KyThi findById(Long id) {
        return kyThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy kỳ thi với ID: " + id));
    }

    public void save(KyThiDTO dto) {
        if (dto.getNgayKetThuc().isBefore(dto.getNgayBatDau())) {
            throw new BusinessException("Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu!");
        }

        KyThi kyThi;
        if (dto.getId() != null) {
            kyThi = findById(dto.getId());
            if (kyThi.getTrangThai() != KyThi.TrangThai.NHAP) {
                // Technically, you might allow updates if it's not DA_KET_THUC, but based on specs:
                // "Không được sửa/xoá kỳ thi đã có thí sinh gán vào (chỉ được sửa khi trangThai = NHAP)"
                throw new BusinessException("Chỉ có thể sửa thông tin kỳ thi ở trạng thái NHÁP!");
            }
        } else {
            kyThi = new KyThi();
            kyThi.setTrangThai(KyThi.TrangThai.NHAP);
        }

        kyThi.setTenKyThi(dto.getTenKyThi());
        kyThi.setNgayBatDau(dto.getNgayBatDau());
        kyThi.setNgayKetThuc(dto.getNgayKetThuc());
        kyThi.setMoTa(dto.getMoTa());

        kyThiRepository.save(kyThi);
    }

    public void delete(Long id) {
        KyThi kyThi = findById(id);
        if (kyThi.getTrangThai() != KyThi.TrangThai.NHAP) {
            throw new BusinessException("Chỉ có thể xoá kỳ thi ở trạng thái NHÁP!");
        }
        kyThiRepository.delete(kyThi);
    }
}
