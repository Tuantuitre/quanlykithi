package com.truong.quanlykythi.config;

import com.truong.quanlykythi.service.NhatKyHeThongService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Ghi nhật ký hệ thống cho các lần đăng nhập THẤT BẠI (sai mật khẩu, tài khoản không tồn tại,
 * tài khoản bị khóa...), rồi chuyển hướng về trang đăng nhập với thông báo lỗi như cũ.
 */
@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private final NhatKyHeThongService nhatKyHeThongService;

    public CustomAuthenticationFailureHandler(NhatKyHeThongService nhatKyHeThongService) {
        this.nhatKyHeThongService = nhatKyHeThongService;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                         AuthenticationException exception) throws IOException, ServletException {
        String email = request.getParameter("email");
        nhatKyHeThongService.ghiDangNhap(email, false, exception.getMessage());
        response.sendRedirect(request.getContextPath() + "/login?error=true");
    }
}
