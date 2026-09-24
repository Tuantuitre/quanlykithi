package com.truong.quanlykythi.controller;

import com.truong.quanlykythi.dto.PhongThiDTO;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.service.PhongThiService;
import com.truong.quanlykythi.service.ThongBaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ExceptionMessageLeakTest {

    @Mock
    private PhongThiService phongThiService;

    @Mock
    private ThongBaoService thongBaoService;

    @Mock
    private BindingResult result;

    @Mock
    private RedirectAttributes redirectAttributes;

    @InjectMocks
    private PhongThiController phongThiController;

    private PhongThiDTO dto;

    @BeforeEach
    void setUp() {
        dto = new PhongThiDTO();
        dto.setTenPhong("P101");
    }

    @Test
    void shouldExposeBusinessExceptionMessage() {
        when(result.hasErrors()).thenReturn(false);
        doThrow(new BusinessException("Lỗi nghiệp vụ chi tiết")).when(phongThiService).save(any(PhongThiDTO.class));

        phongThiController.createPhongThi(dto, result, redirectAttributes);

        verify(redirectAttributes).addFlashAttribute(eq("errorMessage"), eq("Lỗi nghiệp vụ chi tiết"));
    }

    @Test
    void shouldHideGenericExceptionMessage() {
        when(result.hasErrors()).thenReturn(false);
        doThrow(new RuntimeException("Lỗi SQL nhạy cảm hoặc NullPointerException")).when(phongThiService).save(any(PhongThiDTO.class));

        phongThiController.createPhongThi(dto, result, redirectAttributes);

        verify(redirectAttributes).addFlashAttribute(eq("errorMessage"), eq("Có lỗi hệ thống xảy ra khi lưu dữ liệu. Vui lòng thử lại!"));
    }
}
