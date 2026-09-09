package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.GiamThiThongKeDTO;
import com.truong.quanlykythi.dto.ThongKeKyThiDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Controller
@RequestMapping("/admin/ky-thi")
public class ThongKeController {

    private final KyThiRepository kyThiRepository;
    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;

    public ThongKeController(KyThiRepository kyThiRepository,
                             CaThiRepository caThiRepository,
                             ThiSinhRepository thiSinhRepository,
                             CaThiPhongThiRepository caThiPhongThiRepository,
                             PhanCongCoiThiRepository phanCongCoiThiRepository) {
        this.kyThiRepository = kyThiRepository;
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
    }

    @GetMapping("/{id}/thong-ke")
    public String showDashboardThongKe(@PathVariable Long id, Model model) {
        KyThi kyThi = kyThiRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Kỳ thi không tồn tại"));

        ThongKeKyThiDTO dto = new ThongKeKyThiDTO();
        dto.setKyThiId(id);
        dto.setTenKyThi(kyThi.getTenKyThi());
        
        dto.setTongSoCaThi((int) caThiRepository.countByKyThiMonThiKyThiId(id));
        dto.setTongSoPhongThi((int) caThiPhongThiRepository.countByCaThi_KyThiMonThi_KyThi_Id(id));
        dto.setTongSoThiSinh((int) thiSinhRepository.countByCaThi_KyThiMonThi_KyThi_Id(id));

        List<GiamThiThongKeDTO> giamThiThongKes = phanCongCoiThiRepository.countCaThiByGiangVienInKyThi(id);
        dto.setGiamThiThongKes(giamThiThongKes);

        model.addAttribute("kyThi", kyThi);
        model.addAttribute("thongKe", dto);

        return "admin/ky-thi/thong-ke";
    }
}

