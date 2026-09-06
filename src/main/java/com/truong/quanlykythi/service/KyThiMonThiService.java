package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KyThiMonThiFormDTO;
import com.truong.quanlykythi.dto.MonThiDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.KyThiMonThiRepository;
import com.truong.quanlykythi.repository.KyThiRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class KyThiMonThiService {

    private final KyThiMonThiRepository kyThiMonThiRepository;
    private final KyThiRepository kyThiRepository;
    private final MonThiService monThiService;

    public KyThiMonThiService(KyThiMonThiRepository kyThiMonThiRepository,
                              KyThiRepository kyThiRepository,
                              MonThiService monThiService) {
        this.kyThiMonThiRepository = kyThiMonThiRepository;
        this.kyThiRepository = kyThiRepository;
        this.monThiService = monThiService;
    }

    public Page<KyThiMonThi> findByKyThiId(Long kyThiId, Pageable pageable) {
        return kyThiMonThiRepository.findByKyThiId(kyThiId, pageable);
    }

    public KyThiMonThi findById(Long id) {
        return kyThiMonThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy môn thi trong kỳ thi"));
    }

    public void addMonThiToKyThi(Long kyThiId, KyThiMonThiFormDTO formDTO) {
        KyThi kyThi = kyThiRepository.findById(kyThiId)
                .orElseThrow(() -> new BusinessException("Kỳ thi không tồn tại."));

        // Kiểm tra ngày thi nằm trong khoảng thời gian kỳ thi
        if (formDTO.getNgayThi().isBefore(kyThi.getNgayBatDau()) || formDTO.getNgayThi().isAfter(kyThi.getNgayKetThuc())) {
            throw new BusinessException("Ngày thi phải nằm trong khoảng thời gian của kỳ thi (" +
                    kyThi.getNgayBatDau() + " đến " + kyThi.getNgayKetThuc() + ").");
        }

        MonThi monThi;
        if (formDTO.getMonThiId() != null) {
            // Chọn môn thi có sẵn
            monThi = monThiService.findById(formDTO.getMonThiId());
        } else {
            // Tạo môn thi mới
            if (formDTO.getMaMonMoi() == null || formDTO.getMaMonMoi().isBlank() ||
                formDTO.getTenMonMoi() == null || formDTO.getTenMonMoi().isBlank() ||
                formDTO.getThoiLuongPhutMoi() == null) {
                throw new BusinessException("Vui lòng điền đầy đủ thông tin môn thi mới.");
            }
            MonThiDTO newMonDTO = new MonThiDTO();
            newMonDTO.setMaMon(formDTO.getMaMonMoi());
            newMonDTO.setTenMon(formDTO.getTenMonMoi());
            newMonDTO.setThoiLuongPhut(formDTO.getThoiLuongPhutMoi());
            monThi = monThiService.save(newMonDTO);
        }

        // Kiểm tra môn thi đã có trong kỳ thi chưa
        if (kyThiMonThiRepository.existsByKyThiIdAndMonThiId(kyThiId, monThi.getId())) {
            throw new BusinessException("Môn thi '" + monThi.getTenMon() + "' đã được thêm vào kỳ thi này rồi.");
        }

        KyThiMonThi kyThiMonThi = new KyThiMonThi();
        kyThiMonThi.setKyThi(kyThi);
        kyThiMonThi.setMonThi(monThi);
        kyThiMonThi.setNgayThi(formDTO.getNgayThi());

        kyThiMonThiRepository.save(kyThiMonThi);
    }

    public void deleteKyThiMonThi(Long id) {
        KyThiMonThi ktmt = kyThiMonThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Bản ghi không tồn tại."));
        
        // Cần kiểm tra xem đã có ca thi nào cho môn này chưa (phần này tuỳ spec mở rộng, hiện tại chưa cần vì chưa làm ca thi)
        kyThiMonThiRepository.delete(ktmt);
    }
}
