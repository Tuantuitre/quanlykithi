-- =====================================================================
-- 04-nhat-ky-he-thong.sql
-- Bảng Nhật ký hệ thống — phục vụ màn "Quản lý hệ thống" (thay thế mục
-- "Import & Xếp phòng" đã gỡ bỏ khỏi menu Xử lý nghiệp vụ).
--
-- Lưu ý: ứng dụng đang chạy với spring.jpa.hibernate.ddl-auto=update nên
-- Hibernate sẽ TỰ TẠO bảng này khi khởi động lại app. Script này chỉ dành
-- cho việc chạy tay / đối chiếu với các script sql/00-database.sql,
-- sql/03-fix-trang-thai-da-qua.sql đã có sẵn trong dự án.
-- =====================================================================

CREATE TABLE IF NOT EXISTS nhat_ky_he_thong (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    loai_nhat_ky    VARCHAR(30)  NOT NULL COMMENT 'DANG_NHAP | HANH_VI_GIANG_VIEN | HANH_VI_ADMIN',
    tai_khoan       VARCHAR(150) NULL COMMENT 'Email tài khoản thực hiện hành động',
    ho_ten          VARCHAR(200) NULL,
    vai_tro         VARCHAR(30)  NULL,
    hanh_dong       VARCHAR(255) NOT NULL COMMENT 'Tên hành động ngắn gọn, vd: Tạo kỳ thi',
    mo_ta           TEXT         NULL COMMENT 'Chi tiết tham số/nội dung hành động',
    ket_qua         VARCHAR(20)  NULL COMMENT 'THANH_CONG | THAT_BAI',
    ghi_chu_loi     TEXT         NULL,
    dia_chi_ip      VARCHAR(64)  NULL,
    thoi_gian       DATETIME     NOT NULL,

    INDEX idx_nkht_loai (loai_nhat_ky),
    INDEX idx_nkht_thoi_gian (thoi_gian),
    INDEX idx_nkht_tai_khoan (tai_khoan)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
