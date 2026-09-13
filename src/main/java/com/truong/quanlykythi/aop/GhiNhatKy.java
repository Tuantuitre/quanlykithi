package com.truong.quanlykythi.aop;

import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Đánh dấu 1 method controller cần được tự động ghi vào Nhật ký hệ thống mỗi khi được gọi.
 * Việc thu thập chi tiết (tài khoản hiện tại, tham số truyền vào, kết quả thành công/thất bại,
 * địa chỉ IP, thời gian) do {@link NhatKyAspect} đảm nhiệm — nơi dùng annotation này chỉ cần
 * khai báo LOẠI nhật ký và tên hành động ngắn gọn, dễ hiểu để hiển thị trên màn Quản lý hệ thống.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface GhiNhatKy {

    /** Loại nhật ký: HANH_VI_ADMIN hoặc HANH_VI_GIANG_VIEN (đăng nhập/đăng xuất ghi riêng, không qua annotation này). */
    LoaiNhatKy loai();

    /** Tên hành động ngắn gọn, hiển thị trực tiếp trên bảng nhật ký. Ví dụ: "Tạo kỳ thi", "Xóa giảng viên". */
    String hanhDong();
}
