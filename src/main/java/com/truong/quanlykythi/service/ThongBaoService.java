package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.ThongBao;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.ThongBaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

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
                    // Escape HTML tại nguồn ghi (chống Stored XSS): tieuDe/noiDung thường
                    // ghép từ dữ liệu người dùng nhập (tên phòng, mã giảng viên...). Nếu
                    // không escape, một chuỗi như "<img src=x onerror=...>" sẽ chạy được
                    // khi hiển thị lại cho người nhận thông báo (xem layout/main.html).
                    .tieuDe(HtmlUtils.htmlEscape(tieuDe))
                    .noiDung(HtmlUtils.htmlEscape(noiDung))
                    .loaiThongBao(loai)
                    .daDoc(false)
                    .build();
            thongBaoRepository.save(tb);
        });
    }

    public void taoThongBaoChoAdmin(String tieuDe, String noiDung, ThongBao.LoaiThongBao loai) {
        List<NguoiDung> admins = nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.ADMIN);
        String tieuDeAnToan = HtmlUtils.htmlEscape(tieuDe);
        String noiDungAnToan = HtmlUtils.htmlEscape(noiDung);
        for (NguoiDung admin : admins) {
            ThongBao tb = ThongBao.builder()
                    .nguoiDung(admin)
                    .tieuDe(tieuDeAnToan)
                    .noiDung(noiDungAnToan)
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
