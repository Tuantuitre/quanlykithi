-- =====================================================================
-- 02_migration_cleanup_seed.sql
-- Dọn dữ liệu rác + migrate schema (Khoa/KhoaHọc/QUAN_LY/năm học-học kỳ-đợt)
-- + seed dữ liệu mẫu, chạy TRÊN DB đã import từ `kithaai.sql` (baseline thật).
--
-- ĐỌC TRƯỚC KHI CHẠY:
--   1. Backup DB trước: mysqldump quanlykythi > backup_truoc_migrate.sql
--   2. Toàn bộ script chạy tuần tự, có phụ thuộc thứ tự giữa các PHASE —
--      không chạy nhảy cóc/riêng lẻ từng đoạn.
--   3. MariaDB 10.4 (theo header của kithaai.sql) — cú pháp dưới đây đã
--      kiểm tra tương thích MariaDB, không dùng cú pháp riêng của MySQL 8.
--   4. Đây là bước SQL độc lập, đi kèm nhưng KHÔNG thay cho việc sửa code
--      Java (entity/DTO/controller/view) đã mô tả trong
--      `ke-hoach-mo-rong-dot-2.md`. Toàn bộ entity/DTO/controller/view
--      tương ứng đã được cập nhật trong đợt này (xem README của đợt mở
--      rộng) — script này chỉ còn việc chạy trên CSDL thật.
-- =====================================================================

USE `quanlykythi`;

-- Bắt buộc: ép charset kết nối về utf8mb4 ngay từ đầu script — nếu thiếu
-- dòng này, các câu UPDATE ... WHERE cột_chuỗi = 'Khoa Toán' ở PHASE 4/5/6
-- có thể so khớp SAI (hoặc không khớp) tuỳ theo charset mặc định của client
-- đang chạy script (đã tự kiểm chứng: chạy `mysql -u root < script.sql`
-- thiếu SET NAMES từng khiến 1 dòng 'Khoa Toán' không backfill được,
-- gây lỗi "Data truncated for column khoa_id" ở bước ép NOT NULL).
SET NAMES utf8mb4;

-- =====================================================================
-- PHASE 1 — DỌN DỮ LIỆU RÁC (đã rà trực tiếp trên `kithaai.sql`)
-- =====================================================================

-- 1.1. 50 tài khoản `nguoi_dung` vai_tro='SINH_VIEN' (id 7–56) là dữ liệu
-- test/demo còn sót: dùng CHUNG 1 mật khẩu hash, và KHÔNG được tham chiếu
-- bởi bất kỳ bảng nào khác — `thi_sinh` (bảng thật lưu thí sinh dự thi)
-- không có cột nguoi_dung_id, hoàn toàn tách biệt; `thong_bao` hiện chỉ
-- trỏ tới nguoi_dung_id=1 (admin); `giang_vien.nguoi_dung_id` chỉ trỏ tới
-- các tài khoản GIANG_VIEN. Xoá an toàn:
DELETE FROM `nguoi_dung` WHERE `vai_tro` = 'SINH_VIEN';

-- 1.2. Kỳ thi id=2 ("Thi cuối kỳ HK2 2025-2026") là dữ liệu demo dở dang:
--   - Chỉ còn 2 dòng `thi_sinh` rác (id 2, 5) không có sbd/số thứ tự
--     phòng/phòng thi, 1 dòng bị gắn CAM_THI nhưng không có lý do.
--   - `ca_thi` id 1, 2 dưới kỳ thi này KHÔNG có bất kỳ `phan_cong_coi_thi`
--     nào dù kỳ thi đã bị đánh dấu DA_KET_THUC (mâu thuẫn logic).
--   - 3/5 môn thi gốc của kỳ thi này đã bị admin xoá thủ công trước đó
--     (xem `nhat_ky_he_thong` id 15–17: "Xóa môn thi khỏi kỳ thi kyThiId=2").
-- Xoá cascade qua đúng các FK ON DELETE CASCADE đã định nghĩa sẵn trong
-- schema (ky_thi → ky_thi_mon_thi → ca_thi → {ca_thi_phong_thi, thi_sinh,
-- phan_cong_coi_thi}), không cần tắt FOREIGN_KEY_CHECKS:
DELETE FROM `ky_thi` WHERE `id` = 2;

-- Kiểm tra sau dọn rác (kỳ vọng: 16 dòng nguoi_dung, 3 dòng ky_thi):
-- SELECT COUNT(*) FROM nguoi_dung;  -- kỳ vọng 16 (1 admin + 15 giảng viên)
-- SELECT COUNT(*) FROM ky_thi;      -- kỳ vọng 3

-- =====================================================================
-- PHASE 2 — DDL: bảng/cột mới cho Khoa, Khóa học, năm học/học kỳ/đợt,
-- vai trò QUAN_LY
-- =====================================================================

-- 2.1. Bảng Khoa (đơn vị/khoa đào tạo)
CREATE TABLE `khoa` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_khoa` varchar(20) NOT NULL,
  `ten_khoa` varchar(150) NOT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `ma_khoa` (`ma_khoa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.2. Bảng Khóa học (khoá/cohort của thí sinh, vd "K18") — xem giả định
-- G2 trong ke-hoach-mo-rong-dot-2.md: chọn phương án tách bảng, có thể đổi
-- lại thành 1 cột đơn trên thi_sinh nếu quyết định khác đi.
CREATE TABLE `khoa_hoc` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ten_khoa_hoc` varchar(50) NOT NULL,
  `nam_bat_dau` int(11) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `ten_khoa_hoc` (`ten_khoa_hoc`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2.3. `giang_vien`: thêm khoa_id (FK), giữ tạm cột `khoa` cũ để backfill
-- ở PHASE 4 rồi mới drop — không drop ngay để tránh mất dữ liệu nếu 1
-- bước ở giữa lỗi.
ALTER TABLE `giang_vien`
  ADD COLUMN `khoa_id` bigint(20) DEFAULT NULL AFTER `khoa`,
  ADD CONSTRAINT `fk_gv_khoa` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`);

-- 2.4. `thi_sinh`: thêm khoa_id, khoa_hoc_id (nullable — dữ liệu cũ không
-- đủ căn cứ suy ra khoá học chính xác, xem ghi chú PHASE 5)
ALTER TABLE `thi_sinh`
  ADD COLUMN `khoa_id` bigint(20) DEFAULT NULL AFTER `lop`,
  ADD COLUMN `khoa_hoc_id` bigint(20) DEFAULT NULL AFTER `khoa_id`,
  ADD CONSTRAINT `fk_ts_khoa` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`),
  ADD CONSTRAINT `fk_ts_khoahoc` FOREIGN KEY (`khoa_hoc_id`) REFERENCES `khoa_hoc` (`id`);

-- 2.5. `ky_thi`: thêm năm học / học kỳ / loại kỳ thi / đợt — để NULL cho
-- dữ liệu cũ nếu backfill không rõ ràng, ứng dụng validate NOT NULL cho
-- kỳ thi tạo mới ở tầng Service (không ép NOT NULL ở DB, xem mục 5.1 kế
-- hoạch chính).
ALTER TABLE `ky_thi`
  ADD COLUMN `nam_hoc` varchar(20) DEFAULT NULL AFTER `ten_ky_thi`,
  ADD COLUMN `hoc_ky` varchar(20) DEFAULT NULL AFTER `nam_hoc`,
  ADD COLUMN `loai_ky_thi` varchar(20) DEFAULT NULL AFTER `hoc_ky`,
  ADD COLUMN `dot` varchar(20) DEFAULT NULL AFTER `loai_ky_thi`;

-- 2.6. `nguoi_dung`: thêm vai trò QUAN_LY + chức vụ + khoa phụ trách
ALTER TABLE `nguoi_dung`
  MODIFY COLUMN `vai_tro` enum('ADMIN','QUAN_LY','GIANG_VIEN','SINH_VIEN') NOT NULL DEFAULT 'SINH_VIEN',
  ADD COLUMN `chuc_vu_quan_ly` varchar(20) DEFAULT NULL AFTER `vai_tro`,
  ADD COLUMN `khoa_id` bigint(20) DEFAULT NULL AFTER `chuc_vu_quan_ly`,
  ADD CONSTRAINT `fk_nd_khoa` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`);

-- 2.7. `nhat_ky_he_thong`: thêm loại log HANH_VI_QUAN_LY (song song
-- HANH_VI_ADMIN đã có — xem mục 1.3 kế hoạch chính)
ALTER TABLE `nhat_ky_he_thong`
  MODIFY COLUMN `loai_nhat_ky` enum('DANG_NHAP','HANH_VI_GIANG_VIEN','HANH_VI_ADMIN','HANH_VI_QUAN_LY','TRUY_CAP_TRAI_PHEP') NOT NULL;

-- 2.8. `phan_cong_coi_thi.vai_tro` là varchar(50) thường (không phải ENUM
-- ở mức DB, chỉ enum ở tầng Java) → KHÔNG cần ALTER gì ở DB để bỏ
-- GIAM_SAT. Đã rà toàn bộ 32 dòng `phan_cong_coi_thi` thật trong
-- kithaai.sql: chỉ có 'GIAM_THI_1'/'GIAM_THI_2', không có dòng nào
-- 'GIAM_SAT' — nên bước dọn dữ liệu GIAM_SAT (mục 4.2 kế hoạch chính) ở
-- lần dữ liệu này KHÔNG cần chạy migrate/xoá gì thêm. Enum Java + option
-- trong form.html đã được xoá trong đợt code này.

-- =====================================================================
-- PHASE 3 — SEED bảng `khoa` (từ 3 giá trị chuỗi thật đang dùng trong
-- `giang_vien`, cộng 1 khoa mẫu minh hoạ thêm để dropdown có nhiều lựa
-- chọn ngay từ đầu)
-- =====================================================================
INSERT INTO `khoa` (`ma_khoa`, `ten_khoa`) VALUES
  ('CNTT', 'Công nghệ thông tin'),   -- suy từ 'Khoa CNTT' (9 giảng viên đang dùng)
  ('TOAN', 'Toán'),                  -- suy từ 'Khoa Toán' (3 giảng viên đang dùng)
  ('KTE',  'Kinh tế'),               -- suy từ 'Khoa Kinh tế' (3 giảng viên đang dùng)
  ('NN',   'Ngoại ngữ');             -- dữ liệu mẫu minh hoạ thêm, chưa có giảng viên/thí sinh nào thuộc khoa này

-- =====================================================================
-- PHASE 4 — BACKFILL `giang_vien.khoa_id` từ cột chuỗi cũ, rồi khoá NOT
-- NULL và drop cột chuỗi
-- =====================================================================
UPDATE `giang_vien` gv
  JOIN `khoa` k ON (
       (gv.`khoa` = 'Khoa CNTT'     AND k.`ma_khoa` = 'CNTT')
    OR (gv.`khoa` = 'Khoa Toán'     AND k.`ma_khoa` = 'TOAN')
    OR (gv.`khoa` = 'Khoa Kinh tế'  AND k.`ma_khoa` = 'KTE')
  )
SET gv.`khoa_id` = k.`id`;

-- Kiểm tra KHÔNG còn dòng nào chưa map được trước khi ép NOT NULL:
-- SELECT id, ma_gv, khoa FROM giang_vien WHERE khoa_id IS NULL;
-- (kỳ vọng: 0 dòng, vì kithaai.sql chỉ có đúng 3 giá trị 'Khoa CNTT'/'Khoa Toán'/'Khoa Kinh tế')

ALTER TABLE `giang_vien`
  MODIFY COLUMN `khoa_id` bigint(20) NOT NULL,
  DROP FOREIGN KEY `fk_gv_khoa`;
ALTER TABLE `giang_vien`
  ADD CONSTRAINT `fk_gv_khoa` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`);
ALTER TABLE `giang_vien` DROP COLUMN `khoa`;

-- =====================================================================
-- PHASE 5 — SEED `khoa_hoc` mẫu + backfill `thi_sinh.khoa_id`/`khoa_hoc_id`
-- =====================================================================
-- ⚠️ GHI CHÚ QUAN TRỌNG: `kithaai.sql` KHÔNG có sẵn dữ liệu "khoá học"
-- (cohort) cho thí sinh — chỉ có `lop` ('CNTT01'/'CNTT02'). 2 dòng dưới
-- đây là DỮ LIỆU MẪU minh hoạ (K18/K19), gán tạm theo lớp cho có dữ liệu
-- để test — CẦN NGƯỜI DÙNG XÁC NHẬN LẠI khoá học thật của từng lớp trước
-- khi dùng cho dữ liệu thật.
INSERT INTO `khoa_hoc` (`ten_khoa_hoc`, `nam_bat_dau`) VALUES
  ('K18', 2021),
  ('K19', 2022);

-- Toàn bộ thí sinh hiện có (50 thí sinh, lớp CNTT01/CNTT02) đều thuộc
-- Khoa CNTT — suy trực tiếp từ mã lớp, không phải suy diễn ngẫu nhiên:
UPDATE `thi_sinh` ts
  JOIN `khoa` k ON k.`ma_khoa` = 'CNTT'
SET ts.`khoa_id` = k.`id`;

UPDATE `thi_sinh` ts
  JOIN `khoa_hoc` kh ON kh.`ten_khoa_hoc` = 'K18'
SET ts.`khoa_hoc_id` = kh.`id`
WHERE ts.`lop` = 'CNTT01';

UPDATE `thi_sinh` ts
  JOIN `khoa_hoc` kh ON kh.`ten_khoa_hoc` = 'K19'
SET ts.`khoa_hoc_id` = kh.`id`
WHERE ts.`lop` = 'CNTT02';

-- =====================================================================
-- PHASE 6 — BACKFILL `ky_thi.nam_hoc/hoc_ky/loai_ky_thi/dot` cho 3 kỳ
-- thi thật còn lại sau PHASE 1 (id 1, 3, 4) — suy trực tiếp từ
-- `ten_ky_thi` gốc, không phải đoán:
-- =====================================================================
UPDATE `ky_thi` SET
  `nam_hoc` = '2025-2026', `hoc_ky` = 'HOC_KY_1',
  `loai_ky_thi` = 'CUOI_KY', `dot` = 'DOT_1'
WHERE `id` = 1;  -- 'Thi cuối kỳ HK1 2025-2026'

UPDATE `ky_thi` SET
  `nam_hoc` = '2026-2027', `hoc_ky` = 'HOC_KY_1',
  `loai_ky_thi` = 'CUOI_KY', `dot` = 'DOT_1'
WHERE `id` = 3;  -- 'Thi cuối kỳ HK1 2026-2027'

UPDATE `ky_thi` SET
  `nam_hoc` = '2026-2027', `hoc_ky` = 'HOC_KY_1',
  `loai_ky_thi` = 'GIUA_KY', `dot` = 'DOT_1'
WHERE `id` = 4;  -- 'Thi Giữa kỳ HK1  2026-2027'

-- =====================================================================
-- PHASE 7 — SEED 2 tài khoản QUAN_LY mẫu (Trưởng khoa / Phó khoa CNTT)
-- ⚠️ Mật khẩu mẫu: "QuanLy@2026" — ĐỔI NGAY sau khi đăng nhập lần đầu,
-- đây chỉ là hash demo để có tài khoản test luồng phân quyền mới.
-- =====================================================================
INSERT INTO `nguoi_dung`
  (`ma_nd`, `ho_ten`, `email`, `mat_khau`, `vai_tro`, `chuc_vu_quan_ly`, `khoa_id`, `kich_hoat`)
SELECT 'QL001', 'Trưởng khoa CNTT (mẫu)', 'truongkhoa.cntt@eaut.edu.vn',
       '$2a$10$xcKdnoMS3mEsCbgDas4SQeo3K9Bhf.fahU29T1g1yqaJGt4ZrlE6.',
       'QUAN_LY', 'TRUONG_KHOA', k.`id`, 1
FROM `khoa` k WHERE k.`ma_khoa` = 'CNTT';

INSERT INTO `nguoi_dung`
  (`ma_nd`, `ho_ten`, `email`, `mat_khau`, `vai_tro`, `chuc_vu_quan_ly`, `khoa_id`, `kich_hoat`)
SELECT 'QL002', 'Phó khoa CNTT (mẫu)', 'phokhoa.cntt@eaut.edu.vn',
       '$2a$10$xcKdnoMS3mEsCbgDas4SQeo3K9Bhf.fahU29T1g1yqaJGt4ZrlE6.',
       'QUAN_LY', 'PHO_KHOA', k.`id`, 1
FROM `khoa` k WHERE k.`ma_khoa` = 'CNTT';

-- =====================================================================
-- PHASE 8 — KIỂM TRA SAU MIGRATE (chạy tay, đối chiếu số liệu kỳ vọng)
-- =====================================================================
-- SELECT id, ma_khoa, ten_khoa FROM khoa ORDER BY id;
--   kỳ vọng: 4 dòng (CNTT, TOAN, KTE, NN)
-- SELECT id, ma_gv, ho_ten, khoa_id FROM giang_vien WHERE khoa_id IS NULL;
--   kỳ vọng: 0 dòng
-- SELECT id, ma_sv, lop, khoa_id, khoa_hoc_id FROM thi_sinh WHERE khoa_id IS NULL LIMIT 5;
--   kỳ vọng: 0 dòng
-- SELECT id, ten_ky_thi, nam_hoc, hoc_ky, loai_ky_thi, dot FROM ky_thi;
--   kỳ vọng: 3 dòng, đều có đủ 4 cột mới
-- SELECT id, ma_nd, ho_ten, vai_tro, chuc_vu_quan_ly, khoa_id FROM nguoi_dung WHERE vai_tro = 'QUAN_LY';
--   kỳ vọng: 2 dòng (QL001 Trưởng khoa, QL002 Phó khoa), cùng khoa_id = id của CNTT
-- SELECT COUNT(*) FROM nguoi_dung WHERE vai_tro = 'SINH_VIEN';
--   kỳ vọng: 0 (đã dọn ở PHASE 1)
