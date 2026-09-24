package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.PhongThiDTO;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PhongThiService {

    private final PhongThiRepository phongThiRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;

    public PhongThiService(PhongThiRepository phongThiRepository, CaThiPhongThiRepository caThiPhongThiRepository) {
        this.phongThiRepository = phongThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
    }

    public Page<PhongThi> findAll(Pageable pageable) {
        // Đảm bảo luôn có sort cố định theo ID giảm dần để tránh lỗi nhảy trang sau khi update (bản ghi bị đẩy xuống cuối)
        if (pageable.getSort().isUnsorted()) {
            pageable = org.springframework.data.domain.PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "id")
            );
        }
        return phongThiRepository.findAll(pageable);
    }

    public java.util.List<PhongThi> findAll() {
        return phongThiRepository.findAll();
    }

    public PhongThi findById(Long id) {
        return phongThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy phòng thi với ID: " + id));
    }

    public void save(PhongThiDTO dto) {
        PhongThi phongThi;
        if (dto.getId() != null) {
            phongThi = findById(dto.getId());
        } else {
            phongThi = new PhongThi();
        }

        phongThi.setTenPhong(dto.getTenPhong());
        phongThi.setSucChua(dto.getSucChua());

        phongThiRepository.save(phongThi);
    }

    public void delete(Long id) {
        PhongThi phongThi = findById(id);
        
        // Kiểm tra xem phòng thi này có đang được sử dụng ở ca thi nào không
        boolean isUsed = caThiPhongThiRepository.existsByPhongThiId(id);
        if (isUsed) {
            throw new BusinessException("Không thể xoá phòng thi đang được cấu hình cho ca thi!");
        }

        phongThiRepository.delete(phongThi);
    }
}
