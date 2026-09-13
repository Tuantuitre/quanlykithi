package com.truong.quanlykythi.aop;

import com.truong.quanlykythi.service.NhatKyHeThongService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Chặn (around-advice) mọi method có annotation {@link GhiNhatKy}, thực thi method như bình
 * thường rồi tự động ghi 1 dòng vào Nhật ký hệ thống — thành công hay ném lỗi đều được ghi lại
 * (khác nhau ở cờ kết quả), để không bỏ sót hành động nào.
 *
 * Phần "mô tả" của dòng nhật ký được dựng tự động từ tên + giá trị tham số của method (ví dụ:
 * id=5, dto=KyThiDTO(tenKyThi=..., ...)) — BỎ QUA các tham số kỹ thuật (Model, BindingResult,
 * RedirectAttributes, HttpSession, MultipartFile, Authentication...) và ĐẶC BIỆT bỏ qua mọi
 * tham số có tên chứa "matkhau"/"password" để không bao giờ lưu mật khẩu vào nhật ký.
 */
@Aspect
@Component
public class NhatKyAspect {

    private final NhatKyHeThongService nhatKyHeThongService;

    public NhatKyAspect(NhatKyHeThongService nhatKyHeThongService) {
        this.nhatKyHeThongService = nhatKyHeThongService;
    }

    @Around("@annotation(ghiNhatKy)")
    public Object quanhAnhXa(ProceedingJoinPoint pjp, GhiNhatKy ghiNhatKy) throws Throwable {
        String taiKhoan = layTaiKhoanHienTai();
        String moTa = dungMoTa(pjp);

        try {
            Object ketQua = pjp.proceed();
            nhatKyHeThongService.ghi(ghiNhatKy.loai(), taiKhoan, ghiNhatKy.hanhDong(), moTa, true, null);
            return ketQua;
        } catch (Throwable ex) {
            String loiRutGon = ex.getMessage();
            if (loiRutGon != null && loiRutGon.length() > 500) {
                loiRutGon = loiRutGon.substring(0, 500);
            }
            nhatKyHeThongService.ghi(ghiNhatKy.loai(), taiKhoan, ghiNhatKy.hanhDong(), moTa, false, loiRutGon);
            throw ex;
        }
    }

    private String layTaiKhoanHienTai() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        String name = auth.getName();
        return "anonymousUser".equals(name) ? null : name;
    }

    private String dungMoTa(ProceedingJoinPoint pjp) {
        try {
            MethodSignature sig = (MethodSignature) pjp.getSignature();
            String[] tenThamSo = sig.getParameterNames();
            Object[] giaTri = pjp.getArgs();
            List<String> phan = new ArrayList<>();

            for (int i = 0; i < giaTri.length; i++) {
                Object v = giaTri[i];
                String ten = (tenThamSo != null && i < tenThamSo.length) ? tenThamSo[i] : ("arg" + i);

                if (boQuaThamSo(ten, v)) continue;

                String giaTriStr = String.valueOf(v);
                if (giaTriStr.length() > 300) {
                    giaTriStr = giaTriStr.substring(0, 300) + "...";
                }
                phan.add(ten + "=" + giaTriStr);
            }
            return String.join(", ", phan);
        } catch (Exception ex) {
            return null;
        }
    }

    private boolean boQuaThamSo(String tenGoc, Object v) {
        if (v == null) return true;
        String ten = tenGoc == null ? "" : tenGoc.toLowerCase(Locale.ROOT);

        // Không bao giờ ghi mật khẩu vào nhật ký.
        if (ten.contains("matkhau") || ten.contains("password")) return true;

        if (v instanceof org.springframework.ui.Model) return true;
        if (v instanceof BindingResult) return true;
        if (v instanceof org.springframework.web.servlet.mvc.support.RedirectAttributes) return true;
        if (v instanceof jakarta.servlet.http.HttpSession) return true;
        if (v instanceof jakarta.servlet.http.HttpServletRequest) return true;
        if (v instanceof jakarta.servlet.http.HttpServletResponse) return true;
        if (v instanceof MultipartFile) return true;
        if (v instanceof Authentication) return true;

        return false;
    }
}
