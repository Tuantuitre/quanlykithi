-- =============================================================
-- Hệ thống Quản lý Tổ chức Kỳ thi Tập trung
-- File: 00-database.sql
-- Mô tả: Gộp chung Tạo Schema và Dữ liệu mẫu
-- Chạy 1 file duy nhất này để khởi tạo toàn bộ CSDL
-- =============================================================

DROP DATABASE IF EXISTS quanlykythi;
CREATE DATABASE quanlykythi
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE quanlykythi;

-- ---------------------------------------------------------------
-- Bảng: nguoi_dung
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS nguoi_dung (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_nd      VARCHAR(50) UNIQUE COMMENT 'Mã SV / GV / Admin',
    ho_ten     VARCHAR(200) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    mat_khau   VARCHAR(255) NOT NULL COMMENT 'BCrypt hash',
    ngay_sinh  DATE,
    lop        VARCHAR(50),
    vai_tro    ENUM('ADMIN', 'GIANG_VIEN', 'SINH_VIEN') NOT NULL DEFAULT 'SINH_VIEN',
    kich_hoat  TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: giang_vien
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS giang_vien (
    id                    BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_gv                 VARCHAR(20)  NOT NULL UNIQUE,
    ho_ten                VARCHAR(200) NOT NULL,
    khoa                  VARCHAR(150) NOT NULL,
    mon_giang_day_chinh   VARCHAR(200) NOT NULL COMMENT 'Dùng để loại trừ xung đột lợi ích',
    nguoi_dung_id         BIGINT NULL,
    created_at            DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at            DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_gv_nguoidung FOREIGN KEY (nguoi_dung_id)
        REFERENCES nguoi_dung(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: ky_thi
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ky_thi (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    ten_ky_thi    VARCHAR(300) NOT NULL,
    ngay_bat_dau  DATE NOT NULL,
    ngay_ket_thuc DATE NOT NULL,
    trang_thai    ENUM('NHAP', 'DANG_TO_CHUC', 'DA_KET_THUC') NOT NULL DEFAULT 'NHAP',
    mo_ta         TEXT,
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_kt_ngay CHECK (ngay_ket_thuc >= ngay_bat_dau)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: mon_thi
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS mon_thi (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_mon           VARCHAR(20)  NOT NULL UNIQUE,
    ten_mon          VARCHAR(200) NOT NULL,
    thoi_luong_phut  INT NOT NULL DEFAULT 90 COMMENT 'Thời lượng thi (phút)',
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_mon_thoiluong CHECK (thoi_luong_phut > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: ky_thi_mon_thi
-- Môn thi trong 1 kỳ thi cụ thể
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ky_thi_mon_thi (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    ky_thi_id   BIGINT NOT NULL,
    mon_thi_id  BIGINT NOT NULL,
    ngay_thi    DATE NOT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ktmt_kythi  FOREIGN KEY (ky_thi_id)  REFERENCES ky_thi(id)  ON DELETE CASCADE,
    CONSTRAINT fk_ktmt_monthi FOREIGN KEY (mon_thi_id) REFERENCES mon_thi(id) ON DELETE RESTRICT,
    CONSTRAINT uq_kythi_monthi UNIQUE (ky_thi_id, mon_thi_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: phong_thi
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS phong_thi (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    ten_phong   VARCHAR(50) NOT NULL UNIQUE,
    suc_chua    INT NOT NULL,
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT chk_phong_succhua CHECK (suc_chua > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: ca_thi
-- 1 ca thi = 1 môn trong kỳ thi + khung giờ cụ thể
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ca_thi (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    ky_thi_mon_thi_id  BIGINT NOT NULL,
    gio_bat_dau        TIME NOT NULL,
    gio_ket_thuc       TIME NOT NULL,
    ghi_chu            VARCHAR(500),
    created_at         DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_cathi_ktmt FOREIGN KEY (ky_thi_mon_thi_id)
        REFERENCES ky_thi_mon_thi(id) ON DELETE CASCADE,
    CONSTRAINT chk_cathi_gio CHECK (gio_ket_thuc > gio_bat_dau)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: ca_thi_phong_thi
-- Cấu hình phòng nào được dùng cho 1 ca thi
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS ca_thi_phong_thi (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    ca_thi_id    BIGINT NOT NULL,
    phong_thi_id BIGINT NOT NULL,
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ctpt_cathi    FOREIGN KEY (ca_thi_id)    REFERENCES ca_thi(id)    ON DELETE CASCADE,
    CONSTRAINT fk_ctpt_phongthi FOREIGN KEY (phong_thi_id) REFERENCES phong_thi(id) ON DELETE RESTRICT,
    CONSTRAINT uq_cathi_phongthi UNIQUE (ca_thi_id, phong_thi_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: thi_sinh
-- Thí sinh trong 1 ca thi, đã được xếp phòng
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS thi_sinh (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    ma_sv            VARCHAR(20) NOT NULL,
    ho_ten           VARCHAR(200) NOT NULL,
    ngay_sinh        DATE,
    lop              VARCHAR(50),
    sbd              VARCHAR(20) COMMENT 'Số báo danh',
    so_thu_tu_phong  INT COMMENT 'Số thứ tự trong phòng',
    ca_thi_id        BIGINT NOT NULL,
    phong_thi_id     BIGINT,
    trang_thai       ENUM('BINH_THUONG', 'CAM_THI') NOT NULL DEFAULT 'BINH_THUONG',
    ly_do_cam_thi    VARCHAR(255),
    created_at       DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at       DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_ts_cathi    FOREIGN KEY (ca_thi_id)    REFERENCES ca_thi(id)    ON DELETE CASCADE,
    CONSTRAINT fk_ts_phongthi FOREIGN KEY (phong_thi_id) REFERENCES phong_thi(id) ON DELETE SET NULL,
    CONSTRAINT uq_masv_cathi  UNIQUE (ma_sv, ca_thi_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: phan_cong_coi_thi
-- Gán giảng viên vào phòng+ca thi
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS phan_cong_coi_thi (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    giang_vien_id BIGINT NOT NULL,
    ca_thi_id     BIGINT NOT NULL,
    phong_thi_id  BIGINT NOT NULL,
    vai_tro       ENUM('CHINH', 'PHU') NOT NULL DEFAULT 'CHINH',
    created_at    DATETIME DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pcct_giangvien FOREIGN KEY (giang_vien_id) REFERENCES giang_vien(id) ON DELETE CASCADE,
    CONSTRAINT fk_pcct_cathi     FOREIGN KEY (ca_thi_id)     REFERENCES ca_thi(id)     ON DELETE CASCADE,
    CONSTRAINT fk_pcct_phongthi  FOREIGN KEY (phong_thi_id)  REFERENCES phong_thi(id)  ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------
-- Bảng: lich_su_import
-- Log lịch sử import Excel
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS lich_su_import (
    id               BIGINT AUTO_INCREMENT PRIMARY KEY,
    ten_file         VARCHAR(500) NOT NULL,
    nguoi_thuc_hien  VARCHAR(200),
    thoi_gian        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    so_ban_ghi       INT DEFAULT 0,
    ket_qua          ENUM('THANH_CONG', 'THAT_BAI') NOT NULL,
    ghi_chu          TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Index hữu ích
CREATE INDEX idx_thi_sinh_ca_thi ON thi_sinh(ca_thi_id);
CREATE INDEX idx_phan_cong_ca_thi ON phan_cong_coi_thi(ca_thi_id);
CREATE INDEX idx_phan_cong_giang_vien ON phan_cong_coi_thi(giang_vien_id);
CREATE INDEX idx_ky_thi_trang_thai ON ky_thi(trang_thai);


-- =============================================================
-- DỮ LIỆU MẪU (DATA SEED)
-- =============================================================

-- ---------------------------------------------------------------
-- Tài khoản người dùng
-- Mật khẩu gốc: 123456 (BCrypt hash bên dưới)
-- ---------------------------------------------------------------
INSERT INTO nguoi_dung (ma_nd, ho_ten, email, mat_khau, vai_tro) VALUES
('AD01', 'Cán bộ Admin',        'admin@eaut.edu.vn',      '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'ADMIN'),
('GV01', 'Nguyễn Văn A (GV)',   'nguyenvana@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'GIANG_VIEN'),
('GV02', 'Trần Thị B (GV)',     'tranthib@eaut.edu.vn',   '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'GIANG_VIEN'),
('GV03', 'Lê Quốc Hùng',        'lequochung@eaut.edu.vn',  '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'GIANG_VIEN'),
('GV04', 'Phạm Thị Thu Hương',  'phamthuhuong@eaut.edu.vn','$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'GIANG_VIEN'),
('GV05', 'Hoàng Đức Thắng',     'hoangducthang@eaut.edu.vn','$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C','GIANG_VIEN'),
('SV001', 'Sinh viên 1', 'sv1@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV002', 'Sinh viên 2', 'sv2@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV003', 'Sinh viên 3', 'sv3@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV004', 'Sinh viên 4', 'sv4@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV005', 'Sinh viên 5', 'sv5@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV006', 'Sinh viên 6', 'sv6@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV007', 'Sinh viên 7', 'sv7@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV008', 'Sinh viên 8', 'sv8@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV009', 'Sinh viên 9', 'sv9@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV010', 'Sinh viên 10', 'sv10@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV011', 'Sinh viên 11', 'sv11@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV012', 'Sinh viên 12', 'sv12@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV013', 'Sinh viên 13', 'sv13@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV014', 'Sinh viên 14', 'sv14@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV015', 'Sinh viên 15', 'sv15@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV016', 'Sinh viên 16', 'sv16@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV017', 'Sinh viên 17', 'sv17@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV018', 'Sinh viên 18', 'sv18@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV019', 'Sinh viên 19', 'sv19@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV020', 'Sinh viên 20', 'sv20@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV021', 'Sinh viên 21', 'sv21@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV022', 'Sinh viên 22', 'sv22@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV023', 'Sinh viên 23', 'sv23@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV024', 'Sinh viên 24', 'sv24@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV025', 'Sinh viên 25', 'sv25@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV026', 'Sinh viên 26', 'sv26@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV027', 'Sinh viên 27', 'sv27@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV028', 'Sinh viên 28', 'sv28@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV029', 'Sinh viên 29', 'sv29@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV030', 'Sinh viên 30', 'sv30@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV031', 'Sinh viên 31', 'sv31@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV032', 'Sinh viên 32', 'sv32@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV033', 'Sinh viên 33', 'sv33@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV034', 'Sinh viên 34', 'sv34@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV035', 'Sinh viên 35', 'sv35@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV036', 'Sinh viên 36', 'sv36@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV037', 'Sinh viên 37', 'sv37@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV038', 'Sinh viên 38', 'sv38@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV039', 'Sinh viên 39', 'sv39@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV040', 'Sinh viên 40', 'sv40@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV041', 'Sinh viên 41', 'sv41@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV042', 'Sinh viên 42', 'sv42@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV043', 'Sinh viên 43', 'sv43@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV044', 'Sinh viên 44', 'sv44@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV045', 'Sinh viên 45', 'sv45@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV046', 'Sinh viên 46', 'sv46@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV047', 'Sinh viên 47', 'sv47@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV048', 'Sinh viên 48', 'sv48@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV049', 'Sinh viên 49', 'sv49@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN'),
('SV050', 'Sinh viên 50', 'sv50@eaut.edu.vn', '$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C', 'SINH_VIEN');
-- Mật khẩu cho TẤT CẢ tài khoản: 123456

-- ---------------------------------------------------------------
-- Hồ sơ giảng viên
-- ---------------------------------------------------------------
INSERT INTO giang_vien (ma_gv, ho_ten, khoa, mon_giang_day_chinh, nguoi_dung_id) VALUES
('GV001', 'Nguyễn Văn Minh',    'Khoa CNTT',        'Cơ sở dữ liệu',           2),
('GV002', 'Trần Thị Lan',       'Khoa CNTT',        'Lập trình Java',           3),
('GV003', 'Lê Quốc Hùng',       'Khoa Toán',        'Giải tích',                4),
('GV004', 'Phạm Thị Thu Hương', 'Khoa Kinh tế',     'Kinh tế vi mô',            5),
('GV005', 'Hoàng Đức Thắng',    'Khoa CNTT',        'Mạng máy tính',            6);

-- ---------------------------------------------------------------
-- Danh mục môn thi
-- ---------------------------------------------------------------
INSERT INTO mon_thi (ma_mon, ten_mon, thoi_luong_phut) VALUES
('CSDL',  'Cơ sở dữ liệu',           90),
('LTJ',   'Lập trình Java',           90),
('GT',    'Giải tích',                120),
('KTVM',  'Kinh tế vi mô',            90),
('MMT',   'Mạng máy tính',            90);

-- ---------------------------------------------------------------
-- Danh mục phòng thi
-- ---------------------------------------------------------------
INSERT INTO phong_thi (ten_phong, suc_chua) VALUES
('A101', 30),
('A102', 30),
('A103', 25),
('B201', 35),
('B202', 35),
('B203', 30),
('C301', 40),
('C302', 40);

-- ---------------------------------------------------------------
-- Kỳ thi
-- ---------------------------------------------------------------
INSERT INTO ky_thi (ten_ky_thi, ngay_bat_dau, ngay_ket_thuc, trang_thai, mo_ta) VALUES
('Thi cuối kỳ HK1 2025-2026',  '2025-12-15', '2025-12-28', 'DA_KET_THUC', 'Kỳ thi cuối học kỳ 1 năm học 2025-2026'),
('Thi cuối kỳ HK2 2025-2026',  '2026-05-20', '2026-06-05', 'DANG_TO_CHUC', 'Kỳ thi cuối học kỳ 2 năm học 2025-2026'),
('Thi cuối kỳ HK1 2026-2027',  '2026-12-10', '2026-12-25', 'NHAP',         'Kỳ thi cuối học kỳ 1 năm học 2026-2027');

-- ---------------------------------------------------------------
-- Môn thi trong kỳ thi (KyThiMonThi)
-- Kỳ thi 2 (DANG_TO_CHUC)
-- ---------------------------------------------------------------
INSERT INTO ky_thi_mon_thi (ky_thi_id, mon_thi_id, ngay_thi) VALUES
(2, 1, '2026-05-22'),  -- CSDL
(2, 2, '2026-05-24'),  -- LTJ
(2, 3, '2026-05-26'),  -- GT
(2, 4, '2026-05-28'),  -- KTVM
(2, 5, '2026-06-01'); -- MMT

-- ---------------------------------------------------------------
-- Ca thi cho KyThiMonThi: CSDL (ky_thi_mon_thi_id = 1)
-- ---------------------------------------------------------------
INSERT INTO ca_thi (ky_thi_mon_thi_id, gio_bat_dau, gio_ket_thuc, ghi_chu) VALUES
(1, '07:30:00', '09:00:00', 'Ca 1 môn CSDL'),
(2, '07:30:00', '09:00:00', 'Ca 1 môn Lập trình Java');

-- ---------------------------------------------------------------
-- Phòng thi cho ca thi
-- Ca thi 1 (CSDL): dùng A101, A102
-- Ca thi 2 (LTJ): dùng B201
-- ---------------------------------------------------------------
INSERT INTO ca_thi_phong_thi (ca_thi_id, phong_thi_id) VALUES
(1, 1), -- ca 1 → A101
(1, 2), -- ca 1 → A102
(2, 4); -- ca 2 → B201
