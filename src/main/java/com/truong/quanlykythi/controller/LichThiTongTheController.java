package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.CaThiPhongThi;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.service.CaThiService;
import com.truong.quanlykythi.service.KyThiService;
import com.truong.quanlykythi.service.ThiSinhService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/quan-ly/lich-thi-tong-the")
public class LichThiTongTheController {

    private final KyThiService kyThiService;
    private final CaThiService caThiService;
    private final ThiSinhService thiSinhService;

    public LichThiTongTheController(KyThiService kyThiService, CaThiService caThiService, ThiSinhService thiSinhService) {
        this.kyThiService = kyThiService;
        this.caThiService = caThiService;
        this.thiSinhService = thiSinhService;
    }

    @GetMapping
    public String list(Model model,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "") String keyword) {
        
        Page<KyThi> kyThiPage = kyThiService.search(keyword, PageRequest.of(page, size));
        
        model.addAttribute("kyThiPage", kyThiPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        return "quan-ly/lich-thi-tong-the/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        KyThi kyThi = kyThiService.findById(id);
        
        List<CaThi> caThiList = caThiService.findByKyThiId(id);
        
        Map<Long, List<ThiSinh>> thiSinhMap = new HashMap<>();
        Map<Long, List<CaThiPhongThi>> phongThiMap = new HashMap<>();
        for (CaThi ct : caThiList) {
            thiSinhMap.put(ct.getId(), thiSinhService.findByCaThiId(ct.getId()));
            phongThiMap.put(ct.getId(), caThiService.getPhongThiByCaThi(ct.getId()));
        }
        
        model.addAttribute("kyThi", kyThi);
        model.addAttribute("caThiList", caThiList);
        model.addAttribute("thiSinhMap", thiSinhMap);
        model.addAttribute("phongThiMap", phongThiMap);
        
        return "quan-ly/lich-thi-tong-the/detail";
    }
}