package com.truong.quanlykythi.config;

import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.service.NhatKyHeThongService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Ghi nhật ký hệ thống cho các lần đăng nhập THẤT BẠI (sai mật khẩu, tài khoản không tồn tại,
 * tài khoản bị khóa...), rồi chuyển hướng về trang đăng nhập với thông báo lỗi như cũ.
 *
 * Đồng thời tăng bộ đếm "số lần đăng nhập sai liên tiếp" của tài khoản; khi đạt ngưỡng,
 * tài khoản bị khoá tạm thời 15 phút để chống dò mật khẩu tự động (brute-force). Bộ đếm
 * và thời điểm khoá được đặt lại về 0/null ngay khi đăng nhập thành công lần kế tiếp
 * (xem CustomAuthenticationSuccessHandler).
 */
@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

    private static final int SO_LAN_TOI_DA = 5;
    private static final long PHUT_KHOA = 15;

    private final NhatKyHeThongService nhatKyHeThongService;
    private final NguoiDungRepository nguoiDungRepository;

    public CustomAuthenticationFailureHandler(NhatKyHeThongService nhatKyHeThongService,
                                               NguoiDungRepository nguoiDungRepository) {
        this.nhatKyHeThongService = nhatKyHeThongService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                         AuthenticationException exception) throws IOException, ServletException {
        String email = request.getParameter("email");
        nhatKyHeThongService.ghiDangNhap(email, false, exception.getMessage());

        if (email != null && !email.isBlank()) {
            nguoiDungRepository.findByEmail(email).ifPresent(user -> {
                int soLanMoi = user.getSoLanDangNhapSai() + 1;
                user.setSoLanDangNhapSai(soLanMoi);
                if (soLanMoi >= SO_LAN_TOI_DA) {
                    user.setKhoaDenThoiDiem(LocalDateTime.now().plusMinutes(PHUT_KHOA));
                }
                nguoiDungRepository.save(user);
            });
        }

        response.sendRedirect(request.getContextPath() + "/login?error=true");
    }
}
