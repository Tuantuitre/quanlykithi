package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KyThiMonThiFormDTO;
import com.truong.quanlykythi.dto.MonThiDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.KyThiMonThiRepository;
import com.truong.quanlykythi.repository.KyThiRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class KyThiMonThiService {

    private final KyThiMonThiRepository kyThiMonThiRepository;
    private final KyThiRepository kyThiRepository;
    private final MonThiService monThiService;
    private final CaThiRepository caThiRepository;
    private final CaThiService caThiService;

    public KyThiMonThiService(KyThiMonThiRepository kyThiMonThiRepository,
                              KyThiRepository kyThiRepository,
                              MonThiService monThiService,
                              CaThiRepository caThiRepository,
                              CaThiService caThiService) {
        this.kyThiMonThiRepository = kyThiMonThiRepository;
        this.kyThiRepository = kyThiRepository;
        this.monThiService = monThiService;
        this.caThiRepository = caThiRepository;
        this.caThiService = caThiService;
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

        // Đồng bộ trạng thái Hoàn thành theo thời gian thực tế trước khi kiểm tra,
        // tránh trường hợp CSDL chưa kịp cập nhật nhưng ca thi thực tế đã kết thúc.
        caThiService.dongCacCaThiDaKetThuc();

        // Khoá nghiệp vụ: không cho xoá môn thi khỏi kỳ thi nếu đã có ít nhất một
        // ca thi của môn này ở trạng thái Hoàn thành (đã coi thi xong) — dữ liệu
        // đã hoàn thành thì không được sửa/xoá nữa.
        if (coCaThiDaHoanThanh(id)) {
            throw new BusinessException(
                    "Không thể xoá môn thi '" + ktmt.getMonThi().getTenMon()
                            + "' khỏi kỳ thi vì đã có ca thi Hoàn thành.");
        }

        kyThiMonThiRepository.delete(ktmt);
    }

    /**
     * Kiểm tra xem môn thi (trong 1 kỳ thi cụ thể - tức 1 bản ghi KyThiMonThi)
     * đã có ca thi nào ở trạng thái Hoàn thành hay chưa. Dùng trạng thái tính
     * theo thời gian thực (CaThi#isDaKetThucTheoThoiGian) để luôn chính xác dù
     * job định kỳ đóng ca thi chưa kịp chạy.
     */
    @Transactional(readOnly = true)
    public boolean coCaThiDaHoanThanh(Long kyThiMonThiId) {
        List<CaThi> caThiList = caThiRepository.findByKyThiMonThiId(kyThiMonThiId);
        return caThiList.stream().anyMatch(CaThi::isDaKetThucTheoThoiGian);
    }
}
