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
     * Cap nhat gio thi cua ca thi.
     * Khoa nghiep vu: khong cho sua gio thi khi ca thi da o trang thai Hoan thanh
     * (du da chot tay hay da tu dong dong theo thoi gian thuc te), tranh truong
     * hop sua duoc gio thi cua mot ca thi da coi xong.
     */
    public CaThi updateCaThi(Long caThiId, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new BusinessException("Gio ket thuc phai sau gio bat dau.");
        }
        CaThi caThi = findById(caThiId);
        chanNeuCaThiDaHoanThanh(caThi, "Khong the sua gio thi vi ca thi nay da o trang thai Hoan thanh.");
        caThi.setGioBatDau(gioBatDau);
        caThi.setGioKetThuc(gioKetThuc);
        return caThiRepository.save(caThi);
    }

    /**
     * Xoa ca thi. Cascade xoa luon cac CaThiPhongThi neu DB/JPA ho tro.
     * Khoa nghiep vu: khong cho xoa ca thi da o trang thai Hoan thanh.
     */
    public void deleteCaThi(Long caThiId) {
        CaThi caThi = findById(caThiId);
        chanNeuCaThiDaHoanThanh(caThi, "Khong the xoa ca thi nay vi da o trang thai Hoan thanh.");
        // Xoa phong gan truoc
        List<CaThiPhongThi> phongGan = caThiPhongThiRepository.findByCaThiId(caThiId);
        caThiPhongThiRepository.deleteAll(phongGan);
        caThiRepository.delete(caThi);
    }

    /**
     * Chan cac thao tac chinh sua neu ca thi da o trang thai Hoan thanh.
     * Dung getTrangThaiHienTai()/isDaKetThucTheoThoiGian() (tinh theo thoi gian
     * thuc te) thay vi chi doc cot trangThai trong CSDL, de tranh truong hop CSDL
     * chua kip cap nhat (chua den luot scheduler chay) nhung ca thi thuc te da
     * ket thuc va van cho sua/xoa duoc.
     */
    private void chanNeuCaThiDaHoanThanh(CaThi caThi, String thongDiepLoi) {
        if (caThi.isDaKetThucTheoThoiGian()) {
            throw new BusinessException(thongDiepLoi);
        }
    }

    /**
     * Gan phong thi vao ca thi.
     * Quy tac nghiep vu (spec 3.7):
     *   - Khong trung cap (caThiId, phongThiId)
     *   - Khong trung gio cung phong trong cung ngay thi
     * Khoa nghiep vu: khong cho gan them phong khi ca thi da Hoan thanh.
     */
    public void ganPhongThi(Long caThiId, Long phongThiId) {
        CaThi caThi = findById(caThiId);
        chanNeuCaThiDaHoanThanh(caThi, "Khong the gan phong thi vi ca thi nay da o trang thai Hoan thanh.");
        PhongThi phongThi = phongThiRepository.findById(phongThiId)
                .orElseThrow(() -> new BusinessException("Phong thi khong ton tai."));

        // Kiem tra da gan roi chua
        if (caThiPhongThiRepository.existsByCaThiIdAndPhongThiId(caThiId, phongThiId)) {
            throw new BusinessException("Phong '" + phongThi.getTenPhong() + "' da duoc gan vao ca thi nay roi.");
        }

        // Kiem tra trung gio cung phong
        boolean trung = caThiRepository.isPhongTrungGio(
                phongThiId,
                caThi.getKyThiMonThi().getId(),
                caThiId,
                caThi.getGioBatDau(),
                caThi.getGioKetThuc()
        );
        if (trung) {
            throw new BusinessException("Phong '" + phongThi.getTenPhong()
                    + "' da duoc dung cho ca thi khac trung khung gio trong cung ngay.");
        }

        CaThiPhongThi ctpt = new CaThiPhongThi();
        ctpt.setCaThi(caThi);
        ctpt.setPhongThi(phongThi);
        caThiPhongThiRepository.save(ctpt);
    }

    /**
     * Go phong thi khoi ca thi.
     * Khoa nghiep vu: khong cho go phong khi ca thi da Hoan thanh.
     */
    public void goPhongThi(Long caThiPhongThiId) {
        CaThiPhongThi ctpt = caThiPhongThiRepository.findById(caThiPhongThiId)
                .orElseThrow(() -> new BusinessException("Ban ghi gan phong khong ton tai."));
        chanNeuCaThiDaHoanThanh(ctpt.getCaThi(), "Khong the go phong thi vi ca thi nay da o trang thai Hoan thanh.");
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

