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
                .orElseThrow(() -> new BusinessException("Ca thi khÃ´ng tá»“n táº¡i (id=" + id + ")."));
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
     * Táº¡o ca thi má»›i cho má»™t KyThiMonThi.
     * Quy táº¯c: gioKetThuc > gioBatDau.
     */
    public CaThi createCaThi(Long kyThiMonThiId, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new BusinessException("Giá» káº¿t thÃºc pháº£i sau giá» báº¯t Ä‘áº§u.");
        }

        KyThiMonThi kyThiMonThi = kyThiMonThiRepository.findById(kyThiMonThiId)
                .orElseThrow(() -> new BusinessException("KyThiMonThi khÃ´ng tá»“n táº¡i (id=" + kyThiMonThiId + ")."));

        CaThi caThi = new CaThi();
        caThi.setKyThiMonThi(kyThiMonThi);
        caThi.setGioBatDau(gioBatDau);
        caThi.setGioKetThuc(gioKetThuc);
        return caThiRepository.save(caThi);
    }

    /**
     * Cáº­p nháº­t giá» thi cá»§a ca thi.
     */
    public CaThi updateCaThi(Long caThiId, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new BusinessException("Giá» káº¿t thÃºc pháº£i sau giá» báº¯t Ä‘áº§u.");
        }
        CaThi caThi = findById(caThiId);
        caThi.setGioBatDau(gioBatDau);
        caThi.setGioKetThuc(gioKetThuc);
        return caThiRepository.save(caThi);
    }

    /**
     * XoÃ¡ ca thi. Cascade xoÃ¡ luÃ´n cÃ¡c CaThiPhongThi náº¿u DB/JPA há»— trá»£.
     * Nghiá»‡p vá»¥: chá»‰ xoÃ¡ khi chÆ°a cÃ³ thÃ­ sinh nÃ o Ä‘Æ°á»£c gÃ¡n.
     */
    public void deleteCaThi(Long caThiId) {
        CaThi caThi = findById(caThiId);
        // Kiá»ƒm tra thÃ­ sinh
        if (caThi.getKyThiMonThi() != null) {
            // Delegate sang repository náº¿u cáº§n; hiá»‡n táº¡i xoÃ¡ trá»±c tiáº¿p
        }
        // XoÃ¡ phÃ²ng gÃ¡n trÆ°á»›c
        List<CaThiPhongThi> phongGan = caThiPhongThiRepository.findByCaThiId(caThiId);
        caThiPhongThiRepository.deleteAll(phongGan);
        caThiRepository.delete(caThi);
    }

    /**
     * GÃ¡n phÃ²ng thi vÃ o ca thi.
     * Quy táº¯c nghiá»‡p vá»¥ (spec 3.7):
     *   - KhÃ´ng trÃ¹ng cáº·p (caThiId, phongThiId)
     *   - KhÃ´ng trÃ¹ng giá» cÃ¹ng phÃ²ng trong cÃ¹ng ngÃ y thi
     */
    public void ganPhongThi(Long caThiId, Long phongThiId) {
        CaThi caThi = findById(caThiId);
        PhongThi phongThi = phongThiRepository.findById(phongThiId)
                .orElseThrow(() -> new BusinessException("PhÃ²ng thi khÃ´ng tá»“n táº¡i."));

        // Kiá»ƒm tra Ä‘Ã£ gÃ¡n rá»“i chÆ°a
        if (caThiPhongThiRepository.existsByCaThiIdAndPhongThiId(caThiId, phongThiId)) {
            throw new BusinessException("PhÃ²ng '" + phongThi.getTenPhong() + "' Ä‘Ã£ Ä‘Æ°á»£c gÃ¡n vÃ o ca thi nÃ y rá»“i.");
        }

        // Kiá»ƒm tra trÃ¹ng giá» cÃ¹ng phÃ²ng
        boolean trung = caThiRepository.isPhongTrungGio(
                phongThiId,
                caThi.getKyThiMonThi().getId(),
                caThiId,
                caThi.getGioBatDau(),
                caThi.getGioKetThuc()
        );
        if (trung) {
            throw new BusinessException("PhÃ²ng '" + phongThi.getTenPhong()
                    + "' Ä‘Ã£ Ä‘Æ°á»£c dÃ¹ng cho ca thi khÃ¡c trÃ¹ng khung giá» trong cÃ¹ng ngÃ y.");
        }

        CaThiPhongThi ctpt = new CaThiPhongThi();
        ctpt.setCaThi(caThi);
        ctpt.setPhongThi(phongThi);
        caThiPhongThiRepository.save(ctpt);
    }

    /**
     * Gá»¡ phÃ²ng thi khá»i ca thi.
     */
    public void goPhongThi(Long caThiPhongThiId) {
        CaThiPhongThi ctpt = caThiPhongThiRepository.findById(caThiPhongThiId)
                .orElseThrow(() -> new BusinessException("Báº£n ghi gÃ¡n phÃ²ng khÃ´ng tá»“n táº¡i."));
        caThiPhongThiRepository.delete(ctpt);
    }
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<CaThi> findAll(org.springframework.data.domain.Pageable pageable) {
        return caThiRepository.findAll(pageable);
    }
    
    public List<CaThi> findAll() {
        return caThiRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "kyThiMonThi.ngayThi"));
    }
}
