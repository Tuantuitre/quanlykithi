package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.service.ThongKeService;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Profile("dev")
@RestController
public class ApiTestController {

    private final ThongKeService thongKeService;
    private final KyThiRepository kyThiRepository;

    public ApiTestController(ThongKeService thongKeService, KyThiRepository kyThiRepository) {
        this.thongKeService = thongKeService;
        this.kyThiRepository = kyThiRepository;
    }

    @GetMapping("/api/test-thong-ke")
    public Object testThongKe() {
        try {
            return thongKeService.xayDungThongKe(kyThiRepository.findById(1L).get());
        } catch (Exception e) {
            return e.getMessage();
        }
    }
}
