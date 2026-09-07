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
    
    public Page<KyThi> search(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return kyThiRepository.findAll(pageable);
        }
        return kyThiRepository.findByTenKyThiContainingIgnoreCase(keyword.trim(), pageable);
    }

    public KyThi findById(Long id) {
        return kyThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy kỳ thi với ID: " + id));
    }

    public void save(KyThiDTO dto) {
        KyThi kyThi;
        if (dto.getId() != null) {
            kyThi = findById(dto.getId());
        } else {
            kyThi = new KyThi();
        }

        kyThi.setTenKyThi(dto.getTenKyThi());
        kyThi.setNgayBatDau(dto.getNgayBatDau());
        kyThi.setNgayKetThuc(dto.getNgayKetThuc());
        kyThi.setMoTa(dto.getMoTa());
        kyThi.setTrangThai(dto.getTrangThai() != null ? dto.getTrangThai() : KyThi.TrangThai.NHAP);

        kyThiRepository.save(kyThi);
    }

    public void deleteById(Long id) {
        kyThiRepository.deleteById(id);
    }
}