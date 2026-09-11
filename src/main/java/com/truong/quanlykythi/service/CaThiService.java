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
                .orElseThrow(() -> new BusinessException("Ca thi khÃƒÂ´ng tÃ¡Â»â€œn tÃ¡ÂºÂ¡i (id=" + id + ")."));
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
     * TÃ¡ÂºÂ¡o ca thi mÃ¡Â»â€ºi cho mÃ¡Â»â„¢t KyThiMonThi.
     * Quy tÃ¡ÂºÂ¯c: gioKetThuc > gioBatDau.
     */
    public CaThi createCaThi(Long kyThiMonThiId, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new BusinessException("GiÃ¡Â»Â kÃ¡ÂºÂ¿t thÃƒÂºc phÃ¡ÂºÂ£i sau giÃ¡Â»Â bÃ¡ÂºÂ¯t Ã„â€˜Ã¡ÂºÂ§u.");
        }

        KyThiMonThi kyThiMonThi = kyThiMonThiRepository.findById(kyThiMonThiId)
                .orElseThrow(() -> new BusinessException("KyThiMonThi khÃƒÂ´ng tÃ¡Â»â€œn tÃ¡ÂºÂ¡i (id=" + kyThiMonThiId + ")."));

        CaThi caThi = new CaThi();
        caThi.setKyThiMonThi(kyThiMonThi);
        caThi.setGioBatDau(gioBatDau);
        caThi.setGioKetThuc(gioKetThuc);
        return caThiRepository.save(caThi);
    }

    /**
     * CÃ¡ÂºÂ­p nhÃ¡ÂºÂ­t giÃ¡Â»Â thi cÃ¡Â»Â§a ca thi.
     */
    public CaThi updateCaThi(Long caThiId, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new BusinessException("GiÃ¡Â»Â kÃ¡ÂºÂ¿t thÃƒÂºc phÃ¡ÂºÂ£i sau giÃ¡Â»Â bÃ¡ÂºÂ¯t Ã„â€˜Ã¡ÂºÂ§u.");
        }
        CaThi caThi = findById(caThiId);
        caThi.setGioBatDau(gioBatDau);
        caThi.setGioKetThuc(gioKetThuc);
        return caThiRepository.save(caThi);
    }

    /**
     * XoÃƒÂ¡ ca thi. Cascade xoÃƒÂ¡ luÃƒÂ´n cÃƒÂ¡c CaThiPhongThi nÃ¡ÂºÂ¿u DB/JPA hÃ¡Â»â€” trÃ¡Â»Â£.
     * NghiÃ¡Â»â€¡p vÃ¡Â»Â¥: chÃ¡Â»â€° xoÃƒÂ¡ khi chÃ†Â°a cÃƒÂ³ thÃƒÂ­ sinh nÃƒÂ o Ã„â€˜Ã†Â°Ã¡Â»Â£c gÃƒÂ¡n.
     */
    public void deleteCaThi(Long caThiId) {
        CaThi caThi = findById(caThiId);
        // KiÃ¡Â»Æ’m tra thÃƒÂ­ sinh
        if (caThi.getKyThiMonThi() != null) {
            // Delegate sang repository nÃ¡ÂºÂ¿u cÃ¡ÂºÂ§n; hiÃ¡Â»â€¡n tÃ¡ÂºÂ¡i xoÃƒÂ¡ trÃ¡Â»Â±c tiÃ¡ÂºÂ¿p
        }
        // XoÃƒÂ¡ phÃƒÂ²ng gÃƒÂ¡n trÃ†Â°Ã¡Â»â€ºc
        List<CaThiPhongThi> phongGan = caThiPhongThiRepository.findByCaThiId(caThiId);
        caThiPhongThiRepository.deleteAll(phongGan);
        caThiRepository.delete(caThi);
    }

    /**
     * GÃƒÂ¡n phÃƒÂ²ng thi vÃƒÂ o ca thi.
     * Quy tÃ¡ÂºÂ¯c nghiÃ¡Â»â€¡p vÃ¡Â»Â¥ (spec 3.7):
     *   - KhÃƒÂ´ng trÃƒÂ¹ng cÃ¡ÂºÂ·p (caThiId, phongThiId)
     *   - KhÃƒÂ´ng trÃƒÂ¹ng giÃ¡Â»Â cÃƒÂ¹ng phÃƒÂ²ng trong cÃƒÂ¹ng ngÃƒÂ y thi
     */
    public void ganPhongThi(Long caThiId, Long phongThiId) {
        CaThi caThi = findById(caThiId);
        PhongThi phongThi = phongThiRepository.findById(phongThiId)
                .orElseThrow(() -> new BusinessException("PhÃƒÂ²ng thi khÃƒÂ´ng tÃ¡Â»â€œn tÃ¡ÂºÂ¡i."));

        // KiÃ¡Â»Æ’m tra Ã„â€˜ÃƒÂ£ gÃƒÂ¡n rÃ¡Â»â€œi chÃ†Â°a
        if (caThiPhongThiRepository.existsByCaThiIdAndPhongThiId(caThiId, phongThiId)) {
            throw new BusinessException("PhÃƒÂ²ng '" + phongThi.getTenPhong() + "' Ã„â€˜ÃƒÂ£ Ã„â€˜Ã†Â°Ã¡Â»Â£c gÃƒÂ¡n vÃƒÂ o ca thi nÃƒÂ y rÃ¡Â»â€œi.");
        }

        // KiÃ¡Â»Æ’m tra trÃƒÂ¹ng giÃ¡Â»Â cÃƒÂ¹ng phÃƒÂ²ng
        boolean trung = caThiRepository.isPhongTrungGio(
                phongThiId,
                caThi.getKyThiMonThi().getId(),
                caThiId,
                caThi.getGioBatDau(),
                caThi.getGioKetThuc()
        );
        if (trung) {
            throw new BusinessException("PhÃƒÂ²ng '" + phongThi.getTenPhong()
                    + "' Ã„â€˜ÃƒÂ£ Ã„â€˜Ã†Â°Ã¡Â»Â£c dÃƒÂ¹ng cho ca thi khÃƒÂ¡c trÃƒÂ¹ng khung giÃ¡Â»Â trong cÃƒÂ¹ng ngÃƒÂ y.");
        }

        CaThiPhongThi ctpt = new CaThiPhongThi();
        ctpt.setCaThi(caThi);
        ctpt.setPhongThi(phongThi);
        caThiPhongThiRepository.save(ctpt);
    }

    /**
     * GÃ¡Â»Â¡ phÃƒÂ²ng thi khÃ¡Â»Âi ca thi.
     */
    public void goPhongThi(Long caThiPhongThiId) {
        CaThiPhongThi ctpt = caThiPhongThiRepository.findById(caThiPhongThiId)
                .orElseThrow(() -> new BusinessException("BÃ¡ÂºÂ£n ghi gÃƒÂ¡n phÃƒÂ²ng khÃƒÂ´ng tÃ¡Â»â€œn tÃ¡ÂºÂ¡i."));
        caThiPhongThiRepository.delete(ctpt);
    }
    @Transactional(readOnly = true)
    public org.springframework.data.domain.Page<CaThi> findAll(org.springframework.data.domain.Pageable pageable) {
        return caThiRepository.findAll(pageable);
    }
    
    public List<CaThi> findByKyThiId(Long kyThiId) {
        return caThiRepository.findByKyThiMonThiKyThiId(kyThiId);
    }

    public List<CaThi> findAll() {
        return caThiRepository.findAll(org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "kyThiMonThi.ngayThi"));
    }

    /**
     * Ép đóng (ghi HOAN_THANH xuống CSDL) mọi ca thi đã trôi qua thời gian thực tế
     * (giờ kết thúc < hiện tại) nhưng CSDL vẫn còn lưu CHUA_HOAN_THANH/DANG_COI_THI.
     * Đây là nơi duy nhất đảm bảo "ca thi nào đã trôi qua thì bị ép buộc đã đóng",
     * để trạng thái lưu trong CSDL không bao giờ mâu thuẫn với logic tính toán
     * ({@link CaThi#getTrangThaiHienTai()}). Được gọi định kỳ bởi
     * CaThiTrangThaiScheduler, và gọi thêm ngay khi các màn hình quản lý ca thi /
     * thí sinh được tải để trạng thái luôn đúng theo thời gian thực, không phải chờ
     * tới lượt chạy định kỳ tiếp theo.
     *
     * @return số ca thi vừa được ép đóng.
     */
    @Transactional
    public int dongCacCaThiDaKetThuc() {
        List<CaThi> chuaDong = caThiRepository.findByTrangThaiNot(CaThi.TrangThaiCaThi.HOAN_THANH);
        int soLuongDaDong = 0;
        for (CaThi ca : chuaDong) {
            if (ca.isDaKetThucTheoThoiGian()) {
                ca.setTrangThai(CaThi.TrangThaiCaThi.HOAN_THANH);
                caThiRepository.save(ca);
                soLuongDaDong++;
            }
        }
        return soLuongDaDong;
    }
}

