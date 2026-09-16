package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.entity.PhanCongCoiThi;
import com.truong.quanlykythi.entity.ThongBao;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import com.truong.quanlykythi.service.ThongBaoService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/giang-vien")
public class GiangVienDashboardController {

    private final PhanCongCoiThiRepository phanCongCoiThiRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final GiangVienRepository giangVienRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final PasswordEncoder passwordEncoder;
    private final ThongBaoService thongBaoService;

    public GiangVienDashboardController(PhanCongCoiThiRepository phanCongCoiThiRepository, 
                                        NguoiDungRepository nguoiDungRepository, 
                                        GiangVienRepository giangVienRepository,
                                        ThiSinhRepository thiSinhRepository,
                                        PasswordEncoder passwordEncoder,
                                        ThongBaoService thongBaoService) {
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.giangVienRepository = giangVienRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.passwordEncoder = passwordEncoder;
        this.thongBaoService = thongBaoService;
    }

    @GetMapping({"", "/", "/lich-thi"})
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        Optional<NguoiDung> ndOpt = nguoiDungRepository.findByEmail(email);
        if (ndOpt.isPresent()) {
            NguoiDung nd = ndOpt.get();
            model.addAttribute("nguoiDung", nd);
            
            // Tìm GiangVien theo nguoiDungId
            Optional<GiangVien> gvOpt = giangVienRepository.findByNguoiDungId(nd.getId());
            if (gvOpt.isPresent()) {
                GiangVien gv = gvOpt.get();
                model.addAttribute("giangVien", gv);
                
                List<PhanCongCoiThi> dsPhanCong = phanCongCoiThiRepository.findByGiangVienIdOrderByCaThiKyThiMonThiNgayThiDesc(gv.getId());
                model.addAttribute("dsPhanCong", dsPhanCong);
            } else {
                model.addAttribute("giangVien", null);
                model.addAttribute("dsPhanCong", List.of());
            }
        }
        
        return "giang-vien/dashboard";
    }

    @PostMapping("/hoan-thanh/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_GIANG_VIEN, hanhDong = "Xác nhận hoàn thành ca thi")
    public String xacNhanHoanThanh(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Optional<PhanCongCoiThi> pcOpt = phanCongCoiThiRepository.findById(id);
        if (pcOpt.isPresent()) {
            PhanCongCoiThi pc = pcOpt.get();
            pc.setTrangThai(PhanCongCoiThi.TrangThaiGiamThi.DA_HOAN_THANH);
            phanCongCoiThiRepository.save(pc);
            
            // Ghi log
            if (pc.getGiangVien() != null && pc.getGiangVien().getNguoiDung() != null) {
                String tieuDe = "Xác nhận hoàn thành ca thi";
                String noiDung = "Bạn đã xác nhận hoàn thành coi thi môn " + pc.getCaThi().getKyThiMonThi().getMonThi().getTenMon() + ".";
                thongBaoService.taoThongBaoChoNguoiDung(pc.getGiangVien().getNguoiDung().getId(), tieuDe, noiDung, ThongBao.LoaiThongBao.TRANG_THAI_CA_THI);
            }
            
            redirectAttributes.addFlashAttribute("successMsg", "Đã xác nhận hoàn thành ca thi!");
        }
        return "redirect:/giang-vien";
    }

    @PostMapping("/that-bai/{id}")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_GIANG_VIEN, hanhDong = "Báo cáo thất bại ca thi")
    public String xacNhanThatBai(@PathVariable Long id, @RequestParam String lyDo, RedirectAttributes redirectAttributes) {
        Optional<PhanCongCoiThi> pcOpt = phanCongCoiThiRepository.findById(id);
        if (pcOpt.isPresent()) {
            PhanCongCoiThi pc = pcOpt.get();
            pc.setTrangThai(PhanCongCoiThi.TrangThaiGiamThi.THAT_BAI);
            if (lyDo == null || lyDo.trim().isEmpty()) { 
                redirectAttributes.addFlashAttribute("errorMsg", "Vui lòng nhập lý do thất bại!"); 
                return "redirect:/giang-vien"; 
            }
            pc.setLyDo(lyDo.trim());
            phanCongCoiThiRepository.save(pc);
            
            // Ghi log
            if (pc.getGiangVien() != null && pc.getGiangVien().getNguoiDung() != null) {
                String tieuDe = "Báo cáo thất bại ca thi";
                String noiDung = "Bạn đã báo cáo thất bại ca thi môn " + pc.getCaThi().getKyThiMonThi().getMonThi().getTenMon() + " với lý do: " + lyDo.trim();
                thongBaoService.taoThongBaoChoNguoiDung(pc.getGiangVien().getNguoiDung().getId(), tieuDe, noiDung, ThongBao.LoaiThongBao.TRANG_THAI_CA_THI);
            }
            
            redirectAttributes.addFlashAttribute("errorMsg", "Đã báo cáo thất bại ca thi!");
        }
        return "redirect:/giang-vien";
    }

    @GetMapping("/doi-mat-khau")
    public String doiMatKhauForm(Model model) {
        return "giang-vien/doi-mat-khau";
    }

    @PostMapping("/doi-mat-khau")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_GIANG_VIEN, hanhDong = "Đổi mật khẩu")
    public String doiMatKhauSubmit(@RequestParam("matKhauCu") String matKhauCu,
                                   @RequestParam("matKhauMoi") String matKhauMoi,
                                   @RequestParam("xacNhanMatKhau") String xacNhanMatKhau,
                                   RedirectAttributes redirectAttributes) {
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        NguoiDung user = nguoiDungRepository.findByEmail(email).orElse(null);
        if (user == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Không tìm thấy thông tin tài khoản!");
            return "redirect:/giang-vien/doi-mat-khau";
        }
        
        if (!passwordEncoder.matches(matKhauCu, user.getMatKhau())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu cũ không chính xác!");
            return "redirect:/giang-vien/doi-mat-khau";
        }
        
        if (matKhauMoi == null || matKhauMoi.length() < 6) {
            redirectAttributes.addFlashAttribute("errorMessage", "Mật khẩu mới phải có ít nhất 6 ký tự!");
            return "redirect:/giang-vien/doi-mat-khau";
        }
        
        if (!matKhauMoi.equals(xacNhanMatKhau)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Xác nhận mật khẩu không khớp!");
            return "redirect:/giang-vien/doi-mat-khau";
        }
        
        user.setMatKhau(passwordEncoder.encode(matKhauMoi));
        nguoiDungRepository.save(user);
        
        redirectAttributes.addFlashAttribute("successMessage", "Đổi mật khẩu thành công!");
        return "redirect:/giang-vien/doi-mat-khau";
    }

    /**
     * "Phòng thi của tôi" — mục 1.4 ke-hoach-mo-rong-dot-2.md. Liệt kê đầy đủ thông tin
     * phòng thi cho mỗi lượt phân công của giảng viên đang đăng nhập: tên phòng, sức chứa,
     * thời gian ca thi, môn thi, vai trò coi thi, và số thí sinh đã xếp vào đúng phòng đó
     * cho đúng ca thi đó.
     */
    @GetMapping("/phong-thi")
    public String phongThiCuaToi(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();

        Optional<NguoiDung> ndOpt = nguoiDungRepository.findByEmail(email);
        List<PhanCongCoiThi> dsPhanCong = List.of();
        if (ndOpt.isPresent()) {
            Optional<GiangVien> gvOpt = giangVienRepository.findByNguoiDungId(ndOpt.get().getId());
            if (gvOpt.isPresent()) {
                dsPhanCong = phanCongCoiThiRepository
                        .findByGiangVienIdOrderByCaThiKyThiMonThiNgayThiDesc(gvOpt.get().getId());
            }
        }

        // Số thí sinh đã xếp vào đúng phòng + đúng ca thi cho mỗi lượt phân công.
        java.util.Map<Long, Long> soThiSinhTheoPhanCong = new java.util.HashMap<>();
        for (PhanCongCoiThi pc : dsPhanCong) {
            long soLuong = thiSinhRepository.countByCaThiIdAndPhongThiId(pc.getCaThi().getId(), pc.getPhongThi().getId());
            soThiSinhTheoPhanCong.put(pc.getId(), soLuong);
        }

        model.addAttribute("dsPhanCong", dsPhanCong);
        model.addAttribute("soThiSinhTheoPhanCong", soThiSinhTheoPhanCong);
        return "giang-vien/phong-thi";
    }
}

