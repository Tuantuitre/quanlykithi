package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.entity.PhanCongCoiThi;
import com.truong.quanlykythi.entity.PhanCongCoiThi.VaiTroGiamThi;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.service.CaThiService;
import com.truong.quanlykythi.service.KyThiService;
import com.truong.quanlykythi.service.PhanCongCoiThiService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class PhanCongCoiThiController {
    // ===================== DANH SÁCH PHÂN CÔNG TỔNG =====================
    // Bắt buộc chọn kỳ thi trước khi xem/chọn phòng để phân công giám thị — tránh
    // liệt kê lẫn ca thi của nhiều kỳ thi khác nhau trong cùng 1 danh sách.
    @GetMapping("/phan-cong/all")
    public String listAllPhanCong(@RequestParam(required = false) Long kyThiId,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size, Model model) {
        // Đồng bộ trạng thái Hoàn thành theo thời gian thực tế trước khi hiển thị,
        // để cột "Trạng thái" phản ánh đúng ca thi nào đã xong (không sửa được nữa).
        caThiService.dongCacCaThiDaKetThuc();
        model.addAttribute("kyThiList", kyThiService.findAllSapXep());
        model.addAttribute("kyThiId", kyThiId);
        model.addAttribute("activeMenu", "phan-cong");

        if (kyThiId != null) {
            org.springframework.data.domain.Page<com.truong.quanlykythi.entity.CaThi> caThiPage =
                    caThiRepository.findByKyThiMonThiKyThiId(kyThiId,
                            org.springframework.data.domain.PageRequest.of(page, size,
                                    org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "kyThiMonThi.ngayThi")));
            model.addAttribute("caThiPage", caThiPage);
        }
        return "admin/phan-cong/all-list";
    }



    private final PhanCongCoiThiService phanCongCoiThiService;
    private final CaThiRepository caThiRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final GiangVienRepository giangVienRepository;
    private final KyThiService kyThiService;
    private final CaThiService caThiService;

    public PhanCongCoiThiController(PhanCongCoiThiService phanCongCoiThiService,
                                    CaThiRepository caThiRepository,
                                    CaThiPhongThiRepository caThiPhongThiRepository,
                                    GiangVienRepository giangVienRepository,
                                    KyThiService kyThiService,
                                    CaThiService caThiService) {
        this.phanCongCoiThiService = phanCongCoiThiService;
        this.caThiRepository = caThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.giangVienRepository = giangVienRepository;
        this.kyThiService = kyThiService;
        this.caThiService = caThiService;
    }

    @GetMapping("/ca-thi/{caThiId}/phan-cong")
    public String showPhanCongForm(@PathVariable Long caThiId, Model model) {
        // Đồng bộ trạng thái Hoàn thành theo thời gian thực tế trước khi hiển thị.
        caThiService.dongCacCaThiDaKetThuc();
        CaThi caThi = caThiRepository.findById(caThiId)
                .orElseThrow(() -> new IllegalArgumentException("Ca thi khong ton tai"));

        List<CaThiPhongThi> danhSachPhong = caThiPhongThiRepository.findByCaThiId(caThiId);
        List<PhanCongCoiThi> danhSachPhanCong = phanCongCoiThiService.getPhanCongByCaThi(caThiId);

        model.addAttribute("caThi", caThi);
        model.addAttribute("danhSachPhong", danhSachPhong);
        model.addAttribute("danhSachPhanCong", danhSachPhanCong);
        model.addAttribute("giangVienList", giangVienRepository.findAll());
        model.addAttribute("vaiTroList", VaiTroGiamThi.values());
        model.addAttribute("activeMenu", "ky-thi");

        return "admin/phan-cong/form";
    }

    @PostMapping("/ca-thi/{caThiId}/phan-cong")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Phân công giám thị")
    public String savePhanCong(@PathVariable Long caThiId,
                               @RequestParam Long phongThiId,
                               @RequestParam Long giangVienId,
                               @RequestParam VaiTroGiamThi vaiTro,
                               RedirectAttributes redirectAttributes) {
        try {
            phanCongCoiThiService.savePhanCong(caThiId, phongThiId, giangVienId, vaiTro);
            redirectAttributes.addFlashAttribute("successMessage", "Đã phân công giảng viên thành công!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi phân công: " + e.getMessage());
        }
        return "redirect:/admin/ca-thi/" + caThiId + "/phan-cong";
    }

    @PostMapping("/phan-cong/{id}/delete")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_ADMIN, hanhDong = "Gỡ phân công giám thị")
    public String deletePhanCong(@PathVariable Long id, @RequestParam Long caThiId, RedirectAttributes redirectAttributes) {
        try {
            phanCongCoiThiService.deletePhanCong(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gỡ phân công giảng viên!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi xoá: " + e.getMessage());
        }
        return "redirect:/admin/ca-thi/" + caThiId + "/phan-cong";
    }
}

