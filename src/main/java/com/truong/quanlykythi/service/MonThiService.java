package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.MonThiDTO;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.MonThiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MonThiService {

    private final MonThiRepository monThiRepository;

    public MonThiService(MonThiRepository monThiRepository) {
        this.monThiRepository = monThiRepository;
    }

    public List<MonThi> findAll() {
        return monThiRepository.findAll();
    }

    public MonThi findById(Long id) {
        return monThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy môn thi với ID: " + id));
    }

    public MonThi save(MonThiDTO dto) {
        if (dto.getId() == null && monThiRepository.existsByMaMon(dto.getMaMon())) {
            throw new BusinessException("Mã môn thi đã tồn tại: " + dto.getMaMon());
        }

        MonThi monThi;
        if (dto.getId() != null) {
            monThi = findById(dto.getId());
        } else {
            monThi = new MonThi();
        }

        monThi.setMaMon(dto.getMaMon());
        monThi.setTenMon(dto.getTenMon());
        monThi.setThoiLuongPhut(dto.getThoiLuongPhut());

        return monThiRepository.save(monThi);
    }
}
