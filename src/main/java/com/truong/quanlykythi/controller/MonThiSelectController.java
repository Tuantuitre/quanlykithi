package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.service.KyThiService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Trang chọn kỳ thi cho mục "Môn thi & Ca thi" ở menu bên trái. Trước đây menu này chỉ
 * là 1 thông báo (javascript:alert) yêu cầu người dùng tự đi tới Danh sách kỳ thi để bấm
 * xem — nay thay bằng 1 trang thật: liệt kê các kỳ thi, chọn 1 kỳ thi để xem chi tiết
 * môn thi & ca thi của kỳ thi đó (/quan-ly/ky-thi/{id}/mon-thi).
 */
@Controller
@RequestMapping("/quan-ly/mon-thi")
public class MonThiSelectController {

    private final KyThiService kyThiService;

    public MonThiSelectController(KyThiService kyThiService) {
        this.kyThiService = kyThiService;
    }

    @GetMapping
    public String chonKyThi(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "") String keyword,
                            Model model) {
        Page<KyThi> kyThiPage = kyThiService.search(keyword, PageRequest.of(page, 10));
        model.addAttribute("kyThiPage", kyThiPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("activeMenu", "mon-thi");
        return "quan-ly/mon-thi/chon-ky-thi";
    }
}
