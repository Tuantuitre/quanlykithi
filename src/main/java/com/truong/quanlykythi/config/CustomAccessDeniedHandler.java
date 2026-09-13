package com.truong.quanlykythi.config;

import com.truong.quanlykythi.service.NhatKyHeThongService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Xử lý tường minh khi một tài khoản ĐÃ đăng nhập cố truy cập một khu vực không thuộc
 * quyền của mình (ví dụ GIANG_VIEN gọi /admin/**). Trước đây việc này chỉ dựa vào cơ chế
 * auto-resolve mặc định của Spring Boot (map HTTP 403 -> templates/error/403.html) nên
 * không có bản ghi nhật ký nào được tạo ra — không thể tra soát "ai đã cố vào đâu".
 *
 * Handler này: (1) ghi 1 dòng vào nhat_ky_he_thong với đầy đủ tài khoản, vai trò, IP,
 * URI, phương thức HTTP của lần truy cập trái phép, rồi (2) trả HTTP 403 và để cơ chế
 * xử lý lỗi mặc định của Spring Boot tự map sang templates/error/403.html như trước
 * (không đổi giao diện, không đổi URL hiển thị).
 */
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomAccessDeniedHandler.class);

    private final NhatKyHeThongService nhatKyHeThongService;

    public CustomAccessDeniedHandler(NhatKyHeThongService nhatKyHeThongService) {
        this.nhatKyHeThongService = nhatKyHeThongService;
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException, ServletException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String taiKhoan = (auth != null) ? auth.getName() : "anonymous";
        String uri = request.getRequestURI();
        String method = request.getMethod();
        String ip = layDiaChiIp(request);

        String moTa = "Cố truy cập trái phép: " + method + " " + uri + " (IP: " + ip + ")";
        log.warn("Truy cap trai phep - tai khoan={}, uri={}, method={}, ip={}", taiKhoan, uri, method, ip);
        nhatKyHeThongService.ghiTruyCapTraiPhep(taiKhoan, moTa, accessDeniedException.getMessage());

        if (!response.isCommitted()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Không có quyền truy cập");
        }
    }

    private String layDiaChiIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
