package com.truong.quanlykythi.config;

import com.truong.quanlykythi.service.NhatKyHeThongService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Ghi nhật ký hệ thống cho hành động đăng xuất, rồi chuyển hướng về trang đăng nhập như cũ.
 */
@Component
public class CustomLogoutSuccessHandler implements LogoutSuccessHandler {

    private final NhatKyHeThongService nhatKyHeThongService;

    public CustomLogoutSuccessHandler(NhatKyHeThongService nhatKyHeThongService) {
        this.nhatKyHeThongService = nhatKyHeThongService;
    }

    @Override
    public void onLogoutSuccess(HttpServletRequest request, HttpServletResponse response,
                                 Authentication authentication) throws IOException, ServletException {
        if (authentication != null && authentication.getName() != null) {
            nhatKyHeThongService.ghiDangXuat(authentication.getName());
        }
        response.sendRedirect(request.getContextPath() + "/login?logout=true");
    }
}
