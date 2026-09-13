package com.truong.quanlykythi.config;

import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.service.NhatKyHeThongService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final NhatKyHeThongService nhatKyHeThongService;
    private final NguoiDungRepository nguoiDungRepository;

    public CustomAuthenticationSuccessHandler(NhatKyHeThongService nhatKyHeThongService,
                                               NguoiDungRepository nguoiDungRepository) {
        this.nhatKyHeThongService = nhatKyHeThongService;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        // Ghi nhật ký hệ thống: đăng nhập thành công — đầy đủ tài khoản + thời điểm (ngày giờ năm).
        nhatKyHeThongService.ghiDangNhap(authentication.getName(), true, null);

        // Đăng nhập thành công -> đặt lại bộ đếm đăng nhập sai và bỏ khoá tạm thời (nếu có).
        nguoiDungRepository.findByEmail(authentication.getName()).ifPresent(user -> {
            if (user.getSoLanDangNhapSai() != 0 || user.getKhoaDenThoiDiem() != null) {
                user.setSoLanDangNhapSai(0);
                user.setKhoaDenThoiDiem(null);
                nguoiDungRepository.save(user);
            }
        });

        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        for (GrantedAuthority authority : authorities) {
            if (authority.getAuthority().equals("ROLE_ADMIN")) {
                response.sendRedirect("/");
                return;
            } else if (authority.getAuthority().equals("ROLE_GIANG_VIEN")) {
                response.sendRedirect("/giang-vien");
                return;
            }
        }
        
        response.sendRedirect("/");
    }
}