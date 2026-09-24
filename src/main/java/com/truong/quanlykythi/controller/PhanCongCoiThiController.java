package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.KyThi;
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
@RequestMapping("/quan-ly")
public class PhanCongCoiThiController {

    private static final Logger log = LoggerFactory.getLogger(PhanCongCoiThiController.class);
    // ===================== DANH SÁCH PHÂN CÔNG TỔNG =====================
    // Lọc 3 tầng bắt buộc: Năm học -> Học kỳ -> Đợt, rồi mới tới danh sách kỳ thi khớp
    // cả 3 tiêu chí (mục 3.4 ke-hoach-mo-rong-dot-2.md). Mỗi tầng chỉ hiện sau khi tầng
    // trước đã được chọn.
    @GetMapping("/phan-cong/all")
    public String listAllPhanCong(@RequestParam(required = false) String namHoc,
                                  @RequestParam(required = false) KyThi.HocKy hocKy,
                                  @RequestParam(required = false) KyThi.Dot dot,
                                  @RequestParam(required = false) Long kyThiId,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "20") int size, Model model) {
        // Đồng bộ trạng thái Hoàn thành theo thời gian thực tế trước khi hiển thị,
        // để cột "Trạng thái" phản ánh đúng ca thi nào đã xong (không sửa được nữa).
        caThiService.dongCacCaThiDaKetThuc();
        model.addAttribute("activeMenu", "phan-cong");

        // Tầng 1: Năm học — luôn hiển thị đầy đủ danh sách năm học đang có kỳ thi.
        model.addAttribute("danhSachNamHoc", kyThiService.findDistinctNamHoc());
        model.addAttribute("namHoc", namHoc);
        model.addAttribute("hocKy", hocKy);
        model.addAttribute("dot", dot);
        model.addAttribute("kyThiId", kyThiId);

        // Tầng 2: Học kỳ — chỉ liệt kê các học kỳ THỰC SỰ có kỳ thi trong năm học đã chọn.
        if (namHoc != null && !namHoc.isBlank()) {
            List<KyThi.HocKy> danhSachHocKy = kyThiService.findByNamHoc(namHoc).stream()
                    .map(KyThi::getHocKy).filter(java.util.Objects::nonNull).distinct().toList();
            model.addAttribute("danhSachHocKy", danhSachHocKy);
        }

        // Tầng 3: Đợt — chỉ liệt kê các đợt thực sự có kỳ thi trong năm học + học kỳ đã chọn.
        if (namHoc != null && !namHoc.isBlank() && hocKy != null) {
            List<KyThi.Dot> danhSachDot = kyThiService.findByNamHocAndHocKy(namHoc, hocKy).stream()
                    .map(KyThi::getDot).filter(java.util.Objects::nonNull).distinct().toList();
            model.addAttribute("danhSachDot", danhSachDot);
        }

        // Tầng 4: danh sách kỳ thi khớp cả 3 tiêu chí -> chọn kỳ thi -> chọn ca thi.
        if (namHoc != null && !namHoc.isBlank() && hocKy != null && dot != null) {
            model.addAttribute("kyThiList", kyThiService.findByNamHocAndHocKyAndDot(namHoc, hocKy, dot));
        }

        if (kyThiId != null) {
            org.springframework.data.domain.Page<com.truong.quanlykythi.entity.CaThi> caThiPage =
                    caThiRepository.findByKyThiMonThiKyThiId(kyThiId,
                            org.springframework.data.domain.PageRequest.of(page, size,
                                    org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, "kyThiMonThi.ngayThi")));
            model.addAttribute("caThiPage", caThiPage);
        }
        return "quan-ly/phan-cong/all-list";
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

        return "quan-ly/phan-cong/form";
    }

    @PostMapping("/ca-thi/{caThiId}/phan-cong")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Phân công giám thị")
    public String savePhanCong(@PathVariable Long caThiId,
                               @RequestParam Long phongThiId,
                               @RequestParam Long giangVienId,
                               @RequestParam VaiTroGiamThi vaiTro,
                               RedirectAttributes redirectAttributes) {
        try {
            phanCongCoiThiService.savePhanCong(caThiId, phongThiId, giangVienId, vaiTro);
            redirectAttributes.addFlashAttribute("successMessage", "Đã phân công giảng viên thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi phân công: " + e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai PhanCongCoiThiController.savePhanCong", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ca-thi/" + caThiId + "/phan-cong";
    }

    @PostMapping("/phan-cong/{id}/delete")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Gỡ phân công giám thị")
    public String deletePhanCong(@PathVariable Long id, @RequestParam Long caThiId, RedirectAttributes redirectAttributes) {
        try {
            phanCongCoiThiService.deletePhanCong(id);
            redirectAttributes.addFlashAttribute("successMessage", "Đã gỡ phân công giảng viên!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Lỗi khi xoá: " + e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai PhanCongCoiThiController.deletePhanCong", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ca-thi/" + caThiId + "/phan-cong";
    }
}

