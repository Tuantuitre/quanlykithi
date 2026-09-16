package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KhoaHocDTO;
import com.truong.quanlykythi.entity.KhoaHoc;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.KhoaHocRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class KhoaHocService {

    private final KhoaHocRepository khoaHocRepository;
    private final ThiSinhRepository thiSinhRepository;

    public KhoaHocService(KhoaHocRepository khoaHocRepository, ThiSinhRepository thiSinhRepository) {
        this.khoaHocRepository = khoaHocRepository;
        this.thiSinhRepository = thiSinhRepository;
    }

    @Transactional(readOnly = true)
    public List<KhoaHoc> findAll() {
        return khoaHocRepository.findAllByOrderByTenKhoaHocAsc();
    }

    @Transactional(readOnly = true)
    public KhoaHoc findById(Long id) {
        return khoaHocRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Khóa học không tồn tại (id=" + id + ")."));
    }

    public KhoaHoc save(KhoaHocDTO dto) {
        KhoaHoc khoaHoc;
        if (dto.getId() != null) {
            khoaHoc = findById(dto.getId());
            if (khoaHocRepository.existsByTenKhoaHocAndIdNot(dto.getTenKhoaHoc(), dto.getId())) {
                throw new BusinessException("Khóa học '" + dto.getTenKhoaHoc() + "' đã tồn tại.");
            }
        } else {
            khoaHoc = new KhoaHoc();
            if (khoaHocRepository.existsByTenKhoaHoc(dto.getTenKhoaHoc())) {
                throw new BusinessException("Khóa học '" + dto.getTenKhoaHoc() + "' đã tồn tại.");
            }
        }
        khoaHoc.setTenKhoaHoc(dto.getTenKhoaHoc());
        khoaHoc.setNamBatDau(dto.getNamBatDau());
        return khoaHocRepository.save(khoaHoc);
    }

    public void deleteById(Long id) {
        KhoaHoc khoaHoc = findById(id);
        long soThiSinh = thiSinhRepository.countByKhoaHocId(id);
        if (soThiSinh > 0) {
            throw new BusinessException("Không thể xoá khóa học '" + khoaHoc.getTenKhoaHoc() + "' vì còn " + soThiSinh
                    + " thí sinh thuộc khóa học này.");
        }
        khoaHocRepository.delete(khoaHoc);
    }
}
