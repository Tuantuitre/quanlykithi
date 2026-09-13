package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.ThongKeKyThiDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.service.ThongKeService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class HomeController {

    private final KyThiRepository kyThiRepository;
    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final PhongThiRepository phongThiRepository;
    private final GiangVienRepository giangVienRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;
    private final ThongKeService thongKeService;

    public HomeController(KyThiRepository kyThiRepository, 
                          CaThiRepository caThiRepository,
                          ThiSinhRepository thiSinhRepository,
                          PhongThiRepository phongThiRepository,
                          GiangVienRepository giangVienRepository,
                          PhanCongCoiThiRepository phanCongCoiThiRepository,
                          ThongKeService thongKeService) {
        this.kyThiRepository = kyThiRepository;
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.phongThiRepository = phongThiRepository;
        this.giangVienRepository = giangVienRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.thongKeService = thongKeService;
    }

    @GetMapping({"/", "/admin"})
    public String index(Authentication authentication) {
        if (authentication != null) {
            for (GrantedAuthority auth : authentication.getAuthorities()) {
                if (auth.getAuthority().equals("ROLE_ADMIN")) {
                    return "redirect:/admin/dashboard";
                } else if (auth.getAuthority().equals("ROLE_GIANG_VIEN")) {
                    return "redirect:/giang-vien";
                }
            }
        }
        return "redirect:/login";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard(@RequestParam(required = false) Long kyThiId, Model model) {
        long tongSoKyThi = kyThiRepository.count();
        // Đếm theo trạng thái THỰC TẾ (KyThi.getTrangThaiThucTe(), tính theo ngày
        // bắt đầu/kết thúc), KHÔNG dùng countByTrangThai() đếm thẳng cột trangThai
        // thô trong CSDL. Cột thô là giá trị Admin chọn tay nên có thể lệch với
        // thực tế (VD: kỳ thi đã qua ngày kết thúc nhưng cột trangThai vẫn đang là
        // DANG_TO_CHUC/NHAP do dữ liệu cũ trước khi có kiểm tra ở KyThiService) —
        // nếu đếm thẳng sẽ khiến trang chủ báo sai số kỳ thi "Đang tổ chức"/"Nháp".
        List<KyThi.TrangThai> danhSachTrangThaiThucTe = kyThiRepository.findAll().stream()
                .map(KyThi::getTrangThaiThucTe)
                .collect(Collectors.toList());
        long dangToChuc = danhSachTrangThaiThucTe.stream()
                .filter(tt -> tt == KyThi.TrangThai.DANG_TO_CHUC)
                .count();
        long banNhap = danhSachTrangThaiThucTe.stream()
                .filter(tt -> tt == KyThi.TrangThai.NHAP)
                .count();
        
        long tongCaThi = caThiRepository.count();
        long tongThiSinh = thiSinhRepository.count();
        long tongPhongThi = phongThiRepository.count();
        long tongGiangVien = giangVienRepository.count();
        long tongPhanCong = phanCongCoiThiRepository.count();
        
        model.addAttribute("tongKyThi", tongSoKyThi);
        model.addAttribute("dangToChuc", dangToChuc);
        model.addAttribute("nhap", banNhap);
        model.addAttribute("kyThiGanDay", kyThiRepository.findTop5ByOrderByCreatedAtDesc());
        
        model.addAttribute("tongCaThi", tongCaThi);
        model.addAttribute("tongThiSinh", tongThiSinh);
        model.addAttribute("tongPhongThi", tongPhongThi);
        model.addAttribute("tongGiangVien", tongGiangVien);
        model.addAttribute("tongPhanCong", tongPhanCong);

        // ---- Báo cáo thống kê ngay trên Dashboard ----
        // Kỳ thi được chọn qua bộ lọc trên Dashboard; nếu chưa chọn thì mặc định
        // lấy kỳ thi được tạo gần đây nhất.
        Optional<KyThi> kyThiChon = (kyThiId != null)
                ? kyThiRepository.findById(kyThiId)
                : kyThiRepository.findFirstByOrderByCreatedAtDesc();

        if (kyThiChon.isPresent()) {
            ThongKeKyThiDTO thongKe = thongKeService.xayDungThongKe(kyThiChon.get());
            model.addAttribute("thongKe", thongKe);
            model.addAttribute("kyThiDangChon", kyThiChon.get());
        }
        
        return "admin/dashboard";
    }
}
