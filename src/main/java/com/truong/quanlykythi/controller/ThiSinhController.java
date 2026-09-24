package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.truong.quanlykythi.aop.GhiNhatKy;
import com.truong.quanlykythi.dto.ThiSinhDTO;
import com.truong.quanlykythi.dto.ThiSinhManualAddDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.service.CaThiService;
import com.truong.quanlykythi.service.KhoaHocService;
import com.truong.quanlykythi.service.KhoaService;
import com.truong.quanlykythi.service.KyThiService;
import com.truong.quanlykythi.service.LopService;
import com.truong.quanlykythi.service.ThiSinhService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import com.truong.quanlykythi.service.ThongBaoService;
import com.truong.quanlykythi.entity.ThongBao;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ThiSinhController {

    private static final Logger log = LoggerFactory.getLogger(ThiSinhController.class);

    private final ThiSinhService thiSinhService;
    private ThongBaoService thongBaoService;
    private final CaThiService caThiService;
    private final KyThiService kyThiService;
    private final KhoaService khoaService;
    private final KhoaHocService khoaHocService;
    private final LopService lopService;

    public ThiSinhController(ThiSinhService thiSinhService, CaThiService caThiService, KyThiService kyThiService,
                              KhoaService khoaService, KhoaHocService khoaHocService, LopService lopService) {
        this.thiSinhService = thiSinhService;
        this.caThiService = caThiService;
        this.kyThiService = kyThiService;
        this.khoaService = khoaService;
        this.khoaHocService = khoaHocService;
        this.lopService = lopService;
    }

    // =====================================================================
    // GET /quan-ly/ca-thi/{caThiId}/thi-sinh — danh sách thí sinh + form thêm
    // =====================================================================
    @GetMapping("/quan-ly/ca-thi/{caThiId}/thi-sinh")
    public String listThiSinh(@PathVariable Long caThiId,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(required = false) Long editId,
                              Model model) {
        caThiService.dongCacCaThiDaKetThuc();
        CaThi caThi = caThiService.findById(caThiId);
        Pageable pageable = PageRequest.of(page, 20, Sort.by("hoTen").ascending());
        Page<ThiSinh> thiSinhPage = thiSinhService.findByCaThiId(caThiId, pageable);
        List<CaThiPhongThi> phongDaGan = caThiService.findPhongThiOfCaThi(caThiId);

        model.addAttribute("caThi", caThi);
        model.addAttribute("thiSinhPage", thiSinhPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("phongDaGan", phongDaGan);
        model.addAttribute("activeMenu", "ky-thi");
        model.addAttribute("khoaList", khoaService.findAll());
        model.addAttribute("khoaHocList", khoaHocService.findAll());

        // Form thêm mới
        if (!model.containsAttribute("formDTO")) {
            model.addAttribute("formDTO", new ThiSinhDTO());
        }

        // Nếu có editId thì load thí sinh cần sửa
        if (editId != null) {
            ThiSinh ts = thiSinhService.findById(editId);
            ThiSinhDTO editDTO = new ThiSinhDTO();
            editDTO.setId(ts.getId());
            editDTO.setMaSv(ts.getMaSv());
            editDTO.setHoTen(ts.getHoTen());
            editDTO.setNgaySinh(ts.getNgaySinh());
            editDTO.setLop(ts.getLop());
            editDTO.setKhoaId(ts.getKhoa() != null ? ts.getKhoa().getId() : null);
            editDTO.setKhoaHocId(ts.getKhoaHoc() != null ? ts.getKhoaHoc().getId() : null);
            editDTO.setTrangThai(ts.getTrangThai().name());
            editDTO.setLyDoCamThi(ts.getLyDoCamThi());
            editDTO.setPhongThiId(ts.getPhongThi() != null ? ts.getPhongThi().getId() : null);
            model.addAttribute("editDTO", editDTO);
        }

        return "quan-ly/thi-sinh/list";
    }

    // =====================================================================
    // POST /quan-ly/ca-thi/{caThiId}/thi-sinh — thêm thí sinh
    // =====================================================================
    @PostMapping("/quan-ly/ca-thi/{caThiId}/thi-sinh")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Thêm thí sinh")
    public String themThiSinh(@PathVariable Long caThiId,
                              @Valid @ModelAttribute("formDTO") ThiSinhDTO formDTO,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.formDTO", result);
            redirectAttributes.addFlashAttribute("formDTO", formDTO);
            return "redirect:/quan-ly/ca-thi/" + caThiId + "/thi-sinh";
        }
        try {
            thiSinhService.them(caThiId, formDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Thêm thí sinh thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai ThiSinhController.themThiSinh", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ca-thi/" + caThiId + "/thi-sinh";
    }

    // =====================================================================
    // POST /quan-ly/thi-sinh/{id}/sua — cập nhật thí sinh (dùng POST hidden PUT)
    // =====================================================================
    @PostMapping("/quan-ly/thi-sinh/{id}/sua")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Sửa thí sinh")
    public String suaThiSinh(@PathVariable Long id,
                             @Valid @ModelAttribute("editDTO") ThiSinhDTO editDTO,
                             BindingResult result,
                             @RequestParam Long caThiId,
                             RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại.");
            return "redirect:/quan-ly/ca-thi/" + caThiId + "/thi-sinh?editId=" + id;
        }
        try {
            editDTO.setId(id);
            thiSinhService.sua(id, editDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Cập nhật thí sinh thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai ThiSinhController.suaThiSinh", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ca-thi/" + caThiId + "/thi-sinh";
    }

    // =====================================================================
    // POST /quan-ly/thi-sinh/{id}/xoa — xoá thí sinh
    // =====================================================================
    @PostMapping("/quan-ly/thi-sinh/{id}/xoa")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Xóa thí sinh")
    public String xoaThiSinh(@PathVariable Long id,
                             @RequestParam Long caThiId,
                             RedirectAttributes redirectAttributes) {
        try {
            thiSinhService.xoa(id);
            redirectAttributes.addFlashAttribute("successMessage", "Xoá thí sinh thành công!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai ThiSinhController.xoaThiSinh", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/ca-thi/" + caThiId + "/thi-sinh";
    }
    // =====================================================================
    // GET /quan-ly/thi-sinh - Danh sách tất cả thí sinh (Global)
    // =====================================================================
    @GetMapping("/quan-ly/thi-sinh")
    public String listAllThiSinh(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(required = false) String q,
                                 @RequestParam(required = false) String lop,
                                 @RequestParam(required = false) Long khoaId,
                                 Model model) {
        Pageable pageable = PageRequest.of(page, 50, Sort.by("hoTen").ascending());
        // Chỉ hiển thị các lượt đăng ký thuộc ca thi hiện tại/sắp tới — không hiển thị
        // quá khứ. Xem lịch sử đầy đủ (kể cả các ca đã qua) ở màn "Lịch sử thi".
        // Có kèm tìm kiếm/lọc (từ khoá Mã SV/Họ tên, Lớp, Khoa) — bỏ trống thì ra kết quả
        // giống hệt danh sách đầy đủ.
        String tuKhoa = (q != null && !q.isBlank()) ? q.trim() : null;
        String locLop = (lop != null && !lop.isBlank()) ? lop.trim() : null;
        Page<ThiSinh> thiSinhPage = thiSinhService.timKiemDangQuanLy(tuKhoa, locLop, khoaId, pageable);

        model.addAttribute("thiSinhPage", thiSinhPage);
        model.addAttribute("currentPage", page);
        model.addAttribute("activeMenu", "thi-sinh");
        model.addAttribute("caThiList", caThiService.findAll());
        model.addAttribute("kyThiList", kyThiService.findAllSapXep());
        model.addAttribute("khoaList", khoaService.findAll());
        model.addAttribute("khoaHocList", khoaHocService.findAll());
        model.addAttribute("lopList", lopService.findAll());

        // Giữ lại các giá trị tìm kiếm/lọc đang áp dụng để hiển thị lại trên thanh lọc.
        model.addAttribute("q", q);
        model.addAttribute("lopLoc", lop);
        model.addAttribute("khoaIdLoc", khoaId);

        if (!model.containsAttribute("manualAddDTO")) {
            model.addAttribute("manualAddDTO", new ThiSinhManualAddDTO());
        }
        
        return "quan-ly/thi-sinh/all-list";
    }

    // =====================================================================
    // POST /quan-ly/thi-sinh/auto-assign - Tự động xếp phòng (bắt buộc chọn kỳ thi)
    // =====================================================================
    @PostMapping("/quan-ly/thi-sinh/auto-assign")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Tự động xếp phòng thí sinh")
    public String autoAssign(@RequestParam(required = false) Long kyThiId, RedirectAttributes redirectAttributes) {
        try {
            int count = thiSinhService.autoAssignRooms(kyThiId);
            redirectAttributes.addFlashAttribute("successMessage", "Đã tự động xếp phòng thành công cho " + count + " thí sinh!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai ThiSinhController.autoAssign", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/thi-sinh";
    }

    // =====================================================================
    // POST /quan-ly/thi-sinh/them-thu-cong - Thêm sinh viên thủ công (nhiều môn thi)
    // =====================================================================
    @PostMapping("/quan-ly/thi-sinh/them-thu-cong")
    @GhiNhatKy(loai = LoaiNhatKy.HANH_VI_QUAN_LY, hanhDong = "Thêm thí sinh thủ công nhiều môn")
    public String themThuCong(@Valid @ModelAttribute("manualAddDTO") ThiSinhManualAddDTO dto,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Dữ liệu không hợp lệ. Vui lòng kiểm tra lại các trường bắt buộc.");
            return "redirect:/quan-ly/thi-sinh";
        }
        try {
            List<ThiSinh> daTao = thiSinhService.themThuCongNhieuCaThi(dto);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã thêm sinh viên '" + dto.getMaSv() + "' vào " + daTao.size() + " môn thi!");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("errorMessage",  e.getMessage());
        } catch (Exception e) {
        log.error("Loi he thong khi xu ly request tai ThiSinhController.themThuCong", e);
            redirectAttributes.addFlashAttribute("errorMessage", "Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!");
        }
        return "redirect:/quan-ly/thi-sinh";
    }

    // =====================================================================
    // GET /quan-ly/thi-sinh/{id}/chi-tiet - Xem chi tiết thí sinh + lịch sử thi
    // =====================================================================
    @GetMapping("/quan-ly/thi-sinh/{id}/chi-tiet")
    public String chiTietThiSinh(@PathVariable Long id, Model model) {
        ThiSinh thiSinh = thiSinhService.findById(id);
        List<ThiSinh> lichSu = thiSinhService.findLichSuTheoMaSv(thiSinh.getMaSv());

        // "Đang xem" phải luôn trỏ đúng 1 lượt: ca thi sắp tới gần nhất (hoặc đang diễn
        // ra) theo thời gian thực — không phụ thuộc vào việc người dùng bấm vào dòng
        // lịch sử nào để vào trang này. Nếu thí sinh không còn ca thi nào sắp tới,
        // dangXemId = null -> không hiển thị nhãn trạng thái ở bất kỳ dòng nào.
        ThiSinh dangXem = thiSinhService.timDangKyDangXemTheoMaSv(thiSinh.getMaSv());

        model.addAttribute("thiSinh", thiSinh);
        model.addAttribute("lichSu", lichSu);
        model.addAttribute("dangXemId", dangXem != null ? dangXem.getId() : null);
        model.addAttribute("activeMenu", "thi-sinh");
        return "quan-ly/thi-sinh/chi-tiet";
    }

    // =====================================================================
    // GET /quan-ly/thi-sinh/lich-su - Lịch sử thi theo kỳ thi đã chọn
    // =====================================================================
    @GetMapping("/quan-ly/thi-sinh/lich-su")
    public String lichSuTheoKyThi(@RequestParam(required = false) Long kyThiId,
                                  @RequestParam(defaultValue = "0") int page,
                                  Model model) {
        model.addAttribute("kyThiList", kyThiService.findAllSapXep());
        model.addAttribute("activeMenu", "thi-sinh");
        model.addAttribute("kyThiId", kyThiId);

        if (kyThiId != null) {
            KyThi kyThi = kyThiService.findById(kyThiId);
            Pageable pageable = PageRequest.of(page, 50);
            Page<ThiSinh> thiSinhPage = thiSinhService.findByKyThiId(kyThiId, pageable);
            model.addAttribute("kyThi", kyThi);
            model.addAttribute("thiSinhPage", thiSinhPage);
            model.addAttribute("currentPage", page);
        }

        return "quan-ly/thi-sinh/lich-su";
    }
}

