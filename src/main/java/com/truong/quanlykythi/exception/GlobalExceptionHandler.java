package com.truong.quanlykythi.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Xử lý exception tập trung. QUAN TRỌNG: không bao giờ đưa ex.getMessage() / chi tiết kỹ
 * thuật của exception gốc ra view — chỉ hiển thị thông điệp chung chung cho người dùng,
 * còn chi tiết đầy đủ (kèm stack trace) chỉ được ghi vào log phía server để lập trình viên
 * tra soát (xem thêm server.error.include-stacktrace/include-message = never trong
 * application.yml, áp dụng cho các lỗi không đi qua @ControllerAdvice này).
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public String handleBusinessException(BusinessException ex, Model model) {
        // BusinessException là lỗi nghiệp vụ do chính code chủ động ném ra với thông điệp
        // đã được viết sẵn cho người dùng đọc (không lộ chi tiết kỹ thuật) nên vẫn an toàn
        // để hiển thị trực tiếp.
        model.addAttribute("errorMessage", ex.getMessage());
        return "error/business-error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGenericException(Exception ex, Model model) {
        log.error("Loi khong xac dinh khi xu ly request", ex);
        model.addAttribute("errorMessage", "Đã xảy ra lỗi không xác định. Vui lòng thử lại sau hoặc liên hệ quản trị viên.");
        return "error/generic-error";
    }
}
