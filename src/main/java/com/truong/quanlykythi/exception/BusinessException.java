package com.truong.quanlykythi.exception;

/**
 * Exception nghiệp vụ — dùng cho các lỗi do người dùng vi phạm quy tắc nghiệp vụ.
 * Không bao giờ throw vì lỗi kỹ thuật (đó là RuntimeException thuần).
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
    }
}
