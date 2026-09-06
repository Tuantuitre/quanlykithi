package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.PhanCongCoiThi;
import com.truong.quanlykythi.entity.PhanCongCoiThi.VaiTroGiamThi;
import com.truong.quanlykythi.entity.PhongThi;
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

    public PhanCongCoiThiService(PhanCongCoiThiRepository phanCongCoiThiRepository,
                                 CaThiRepository caThiRepository,
                                 GiangVienRepository giangVienRepository,
                                 PhongThiRepository phongThiRepository) {
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.caThiRepository = caThiRepository;
        this.giangVienRepository = giangVienRepository;
        this.phongThiRepository = phongThiRepository;
    }

    public List<PhanCongCoiThi> getPhanCongByCaThi(Long caThiId) {
        return phanCongCoiThiRepository.findByCaThiId(caThiId);
    }

    @Transactional
    public void savePhanCong(Long caThiId, Long phongThiId, Long giangVienId, VaiTroGiamThi vaiTro) {
        CaThi caThi = caThiRepository.findById(caThiId).orElseThrow();
        PhongThi phongThi = phongThiRepository.findById(phongThiId).orElseThrow();
        GiangVien giangVien = giangVienRepository.findById(giangVienId).orElseThrow();

        // Kiểm tra xem phòng/ca thi đó đã có vai trò này chưa?
        // (Nếu cần có thể thêm logic validation ở đây)
        
        PhanCongCoiThi pc = new PhanCongCoiThi();
        pc.setCaThi(caThi);
        pc.setPhongThi(phongThi);
        pc.setGiangVien(giangVien);
        pc.setVaiTro(vaiTro);

        phanCongCoiThiRepository.save(pc);
    }

    @Transactional
    public void deletePhanCong(Long id) {
        phanCongCoiThiRepository.deleteById(id);
    }
}
