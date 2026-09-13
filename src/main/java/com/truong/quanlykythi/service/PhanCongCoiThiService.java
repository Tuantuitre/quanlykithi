package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.PhanCongCoiThi;
import com.truong.quanlykythi.entity.PhanCongCoiThi.VaiTroGiamThi;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.entity.ThongBao;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PhanCongCoiThiService {

    private final PhanCongCoiThiRepository phanCongCoiThiRepository;
    private final CaThiRepository caThiRepository;
    private final GiangVienRepository giangVienRepository;
    private final PhongThiRepository phongThiRepository;
    private final ThongBaoService thongBaoService;

    public PhanCongCoiThiService(PhanCongCoiThiRepository phanCongCoiThiRepository,
                                 CaThiRepository caThiRepository,
                                 GiangVienRepository giangVienRepository,
                                 PhongThiRepository phongThiRepository,
                                 ThongBaoService thongBaoService) {
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.caThiRepository = caThiRepository;
        this.giangVienRepository = giangVienRepository;
        this.phongThiRepository = phongThiRepository;
        this.thongBaoService = thongBaoService;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public org.springframework.data.domain.Page<PhanCongCoiThi> findAll(org.springframework.data.domain.Pageable pageable) {
        return phanCongCoiThiRepository.findAll(pageable);
    }
    
    public List<PhanCongCoiThi> getPhanCongByCaThi(Long caThiId) {
        return phanCongCoiThiRepository.findByCaThiId(caThiId);
    }

    @Transactional
    public void savePhanCong(Long caThiId, Long phongThiId, Long giangVienId, VaiTroGiamThi vaiTro) {
        CaThi caThi = caThiRepository.findById(caThiId).orElseThrow();
        if (caThi.isDaKetThucTheoThoiGian()) {
            throw new com.truong.quanlykythi.exception.BusinessException(
                    "Không thể phân công giảng viên vì ca thi này đã ở trạng thái Hoàn thành.");
        }
        PhongThi phongThi = phongThiRepository.findById(phongThiId).orElseThrow();
        GiangVien giangVien = giangVienRepository.findById(giangVienId).orElseThrow();
        
        PhanCongCoiThi pc = new PhanCongCoiThi();
        pc.setCaThi(caThi);
        pc.setPhongThi(phongThi);
        pc.setGiangVien(giangVien);
        pc.setVaiTro(vaiTro);

        phanCongCoiThiRepository.save(pc);
        
        if (giangVien.getNguoiDung() != null) {
            String tieuDe = "Phân công coi thi mới";
            String noiDung = "Bạn đã được phân công coi thi môn " + caThi.getKyThiMonThi().getMonThi().getTenMon() + 
                             " vào ngày " + caThi.getKyThiMonThi().getNgayThi() + 
                             " tại phòng " + phongThi.getTenPhong() + ".";
            thongBaoService.taoThongBaoChoNguoiDung(giangVien.getNguoiDung().getId(), tieuDe, noiDung, ThongBao.LoaiThongBao.PHAN_CONG);
        }
    }

    @Transactional
    public void deletePhanCong(Long id) {
        phanCongCoiThiRepository.findById(id).ifPresent(pc -> {
            GiangVien giangVien = pc.getGiangVien();
            CaThi caThi = pc.getCaThi();
            PhongThi phongThi = pc.getPhongThi();
            if (caThi.isDaKetThucTheoThoiGian()) {
                throw new com.truong.quanlykythi.exception.BusinessException(
                        "Không thể gỡ phân công giảng viên vì ca thi này đã ở trạng thái Hoàn thành.");
            }
            
            if (giangVien.getNguoiDung() != null) {
                String tieuDe = "Hủy phân công coi thi";
                String noiDung = "Lịch phân công coi thi môn " + caThi.getKyThiMonThi().getMonThi().getTenMon() + 
                                 " vào ngày " + caThi.getKyThiMonThi().getNgayThi() + 
                                 " tại phòng " + phongThi.getTenPhong() + " đã bị hủy.";
                thongBaoService.taoThongBaoChoNguoiDung(giangVien.getNguoiDung().getId(), tieuDe, noiDung, ThongBao.LoaiThongBao.PHAN_CONG);
            }
            phanCongCoiThiRepository.deleteById(id);
        });
    }
}
