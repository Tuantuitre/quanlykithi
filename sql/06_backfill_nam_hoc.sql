/*
================================================================================
 06_backfill_nam_hoc.sql — chuẩn bị dữ liệu cho chức năng "Tổng quan hệ thống 5 năm"

 1) Chuẩn hoá ky_thi.nam_hoc: điền cho dòng NULL hoặc sai định dạng (vd "2025",
    "2025-2027") theo ngay_bat_dau:
        tháng >= 8  ->  YYYY-(YYYY+1)
        tháng <= 7  ->  (YYYY-1)-YYYY        (thi hè 07/2026 thuộc 2025-2026)
    Chỉ đụng dòng KHÔNG hợp lệ; giá trị đúng định dạng được giữ nguyên.
 2) Tạo INDEX idx_ky_thi_nam_hoc (nếu chưa có) — cách viết chạy được cả MySQL lẫn MariaDB.

 Idempotent: chạy lại nhiều lần không đổi thêm gì.
================================================================================
*/
USE `quanlykythi`;

UPDATE `ky_thi`
SET `nam_hoc` = CASE
        WHEN MONTH(`ngay_bat_dau`) >= 8
            THEN CONCAT(YEAR(`ngay_bat_dau`), '-', YEAR(`ngay_bat_dau`) + 1)
        ELSE CONCAT(YEAR(`ngay_bat_dau`) - 1, '-', YEAR(`ngay_bat_dau`))
    END
WHERE `nam_hoc` IS NULL
   OR `nam_hoc` NOT REGEXP '^[0-9]{4}-[0-9]{4}$'
   OR CAST(SUBSTRING(`nam_hoc`, 6, 4) AS UNSIGNED) <> CAST(SUBSTRING(`nam_hoc`, 1, 4) AS UNSIGNED) + 1;

SET @idx_ton_tai := (SELECT COUNT(*) FROM information_schema.statistics
                     WHERE table_schema = DATABASE() AND table_name = 'ky_thi'
                       AND index_name = 'idx_ky_thi_nam_hoc');
SET @sql_idx := IF(@idx_ton_tai = 0,
                   'CREATE INDEX `idx_ky_thi_nam_hoc` ON `ky_thi` (`nam_hoc`)',
                   'SELECT ''idx_ky_thi_nam_hoc da ton tai'' AS ghi_chu');
PREPARE stmt_idx FROM @sql_idx;
EXECUTE stmt_idx;
DEALLOCATE PREPARE stmt_idx;

-- Kiểm tra: mọi kỳ thi phải có nam_hoc đúng định dạng (kết quả mong đợi: 0)
SELECT COUNT(*) AS ky_thi_nam_hoc_chua_hop_le
FROM `ky_thi`
WHERE `nam_hoc` IS NULL OR `nam_hoc` NOT REGEXP '^[0-9]{4}-[0-9]{4}$';
