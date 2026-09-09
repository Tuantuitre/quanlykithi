package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.ThongBao;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.ThongBaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ThongBaoService {

    private final ThongBaoRepository thongBaoRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public ThongBaoService(ThongBaoRepository thongBaoRepository, NguoiDungRepository nguoiDungRepository) {
        this.thongBaoRepository = thongBaoRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    public void taoThongBaoChoNguoiDung(Long nguoiDungId, String tieuDe, String noiDung, ThongBao.LoaiThongBao loai) {
        nguoiDungRepository.findById(nguoiDungId).ifPresent(nd -> {
            ThongBao tb = ThongBao.builder()
                    .nguoiDung(nd)
                    .tieuDe(tieuDe)
                    .noiDung(noiDung)
                    .loaiThongBao(loai)
                    .daDoc(false)
                    .build();
            thongBaoRepository.save(tb);
        });
    }

    public void taoThongBaoChoAdmin(String tieuDe, String noiDung, ThongBao.LoaiThongBao loai) {
        List<NguoiDung> admins = nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.ADMIN);
        for (NguoiDung admin : admins) {
            ThongBao tb = ThongBao.builder()
                    .nguoiDung(admin)
                    .tieuDe(tieuDe)
                    .noiDung(noiDung)
                    .loaiThongBao(loai)
                    .daDoc(false)
                    .build();
            thongBaoRepository.save(tb);
        }
    }

    public List<ThongBao> layDanhSachMoiNhat(Long nguoiDungId) {
        return thongBaoRepository.findTop20ByNguoiDungIdOrderByCreatedAtDesc(nguoiDungId);
    }

    public long demSoChuaDoc(Long nguoiDungId) {
        return thongBaoRepository.countByNguoiDungIdAndDaDocFalse(nguoiDungId);
    }

    public void danhDauTatCaDaDoc(Long nguoiDungId) {
        List<ThongBao> unreadList = thongBaoRepository.findByNguoiDungIdAndDaDocFalse(nguoiDungId);
        unreadList.forEach(tb -> tb.setDaDoc(true));
        thongBaoRepository.saveAll(unreadList);
    }

    public void danhDauDaDoc(Long id) {
        thongBaoRepository.findById(id).ifPresent(tb -> {
            tb.setDaDoc(true);
            thongBaoRepository.save(tb);
        });
    }
}
