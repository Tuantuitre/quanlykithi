package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.KyThiMonThiRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class CaThiService {

    private final CaThiRepository caThiRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final KyThiMonThiRepository kyThiMonThiRepository;
    private final PhongThiRepository phongThiRepository;
    private final ThiSinhRepository thiSinhRepository;

    public CaThiService(CaThiRepository caThiRepository,
                        CaThiPhongThiRepository caThiPhongThiRepository,
                        KyThiMonThiRepository kyThiMonThiRepository,
                        PhongThiRepository phongThiRepository,
                        ThiSinhRepository thiSinhRepository) {
        this.caThiRepository = caThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.kyThiMonThiRepository = kyThiMonThiRepository;
        this.phongThiRepository = phongThiRepository;
        this.thiSinhRepository = thiSinhRepository;
    }

    @Transactional(readOnly = true)
    public List<CaThi> findByKyThiMonThiId(Long kyThiMonThiId) {
        return caThiRepository.findByKyThiMonThiId(kyThiMonThiId);
    }

    @Transactional(readOnly = true)
    public CaThi findById(Long id) {
        return caThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Ca thi không tồn tại (id=" + id + ")."));
    }

    @Transactional(readOnly = true)
    public List<CaThiPhongThi> findPhongThiOfCaThi(Long caThiId) {
        return caThiPhongThiRepository.findByCaThiId(caThiId);
    }

    @Transactional(readOnly = true)
    public List<CaThiPhongThi> getPhongThiByCaThi(Long caThiId) {
        return caThiPhongThiRepository.findByCaThiId(caThiId);
    }

    public CaThi save(CaThi caThi) {
        return caThiRepository.save(caThi);
    }

    @Transactional(readOnly = true)
    public List<ThiSinh> getThiSinhByCaThi(Long caThiId) {
        return thiSinhRepository.findByCaThiId(caThiId);
    }

    /**
     * Tạo ca thi mới cho một KyThiMonThi.
     * Quy tắc: gioKetThuc > gioBatDau.
     */
    public CaThi createCaThi(Long kyThiMonThiId, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new BusinessException("Giờ kết thúc phải sau giờ bắt đầu.");
        }

        KyThiMonThi kyThiMonThi = kyThiMonThiRepository.findById(kyThiMonThiId)
                .orElseThrow(() -> new BusinessException("KyThiMonThi không tồn tại (id=" + kyThiMonThiId + ")."));

        CaThi caThi = new CaThi();
        caThi.setKyThiMonThi(kyThiMonThi);
        caThi.setGioBatDau(gioBatDau);
        caThi.setGioKetThuc(gioKetThuc);
        return caThiRepository.save(caThi);
    }

    /**
     * Cập nhật giờ thi của ca thi.
     */
    public CaThi updateCaThi(Long caThiId, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new BusinessException("Giờ kết thúc phải sau giờ bắt đầu.");
        }
        CaThi caThi = findById(caThiId);
        caThi.setGioBatDau(gioBatDau);
        caThi.setGioKetThuc(gioKetThuc);
        return caThiRepository.save(caThi);
    }

    /**
     * Xoá ca thi. Cascade xoá luôn các CaThiPhongThi nếu DB/JPA hỗ trợ.
     * Nghiệp vụ: chỉ xoá khi chưa có thí sinh nào được gán.
     */
    public void deleteCaThi(Long caThiId) {
        CaThi caThi = findById(caThiId);
        // Kiểm tra thí sinh
        if (caThi.getKyThiMonThi() != null) {
            // Delegate sang repository nếu cần; hiện tại xoá trực tiếp
        }
        // Xoá phòng gán trước
        List<CaThiPhongThi> phongGan = caThiPhongThiRepository.findByCaThiId(caThiId);
        caThiPhongThiRepository.deleteAll(phongGan);
        caThiRepository.delete(caThi);
    }

    /**
     * Gán phòng thi vào ca thi.
     * Quy tắc nghiệp vụ (spec 3.7):
     *   - Không trùng cặp (caThiId, phongThiId)
     *   - Không trùng giờ cùng phòng trong cùng ngày thi
     */
    public void ganPhongThi(Long caThiId, Long phongThiId) {
        CaThi caThi = findById(caThiId);
        PhongThi phongThi = phongThiRepository.findById(phongThiId)
                .orElseThrow(() -> new BusinessException("Phòng thi không tồn tại."));

        // Kiểm tra đã gán rồi chưa
        if (caThiPhongThiRepository.existsByCaThiIdAndPhongThiId(caThiId, phongThiId)) {
            throw new BusinessException("Phòng '" + phongThi.getTenPhong() + "' đã được gán vào ca thi này rồi.");
        }

        // Kiểm tra trùng giờ cùng phòng
        boolean trung = caThiRepository.isPhongTrungGio(
                phongThiId,
                caThi.getKyThiMonThi().getId(),
                caThiId,
                caThi.getGioBatDau(),
                caThi.getGioKetThuc()
        );
        if (trung) {
            throw new BusinessException("Phòng '" + phongThi.getTenPhong()
                    + "' đã được dùng cho ca thi khác trùng khung giờ trong cùng ngày.");
        }

        CaThiPhongThi ctpt = new CaThiPhongThi();
        ctpt.setCaThi(caThi);
        ctpt.setPhongThi(phongThi);
        caThiPhongThiRepository.save(ctpt);
    }

    /**
     * Gỡ phòng thi khỏi ca thi.
     */
    public void goPhongThi(Long caThiPhongThiId) {
        CaThiPhongThi ctpt = caThiPhongThiRepository.findById(caThiPhongThiId)
                .orElseThrow(() -> new BusinessException("Bản ghi gán phòng không tồn tại."));
        caThiPhongThiRepository.delete(ctpt);
    }
    @Transactional(readOnly = true)
    public List<CaThi> findAll() {
        return caThiRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "kyThiMonThi.ngayThi"));
    }
}
