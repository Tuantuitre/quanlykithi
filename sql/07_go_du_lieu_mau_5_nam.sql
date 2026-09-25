/*
================================================================================
 07_go_du_lieu_mau_5_nam.sql — GỠ dữ liệu mô phỏng (nếu CSDL của bạn từng nạp
 06_du_lieu_mau_5_nam.sql hoặc quanlykythi_full_5nam.sql), giữ lại dữ liệu thật.

 Dự án không còn dùng dữ liệu mô phỏng: màn "Tổng quan 5 năm" chỉ đọc dữ liệu thật
 trong CSDL. File này chỉ cần chạy MỘT LẦN trên CSDL cũ; CSDL mới không cần.

 Phần bị gỡ (nhận diện CHÍNH XÁC, không đoán):
   - ky_thi có mo_ta bắt đầu bằng '[DEMO-5NAM]'  (id 101..123)
   - ky_thi_mon_thi id 1001..1087 thuộc các kỳ thi trên, hoặc gắn vào kỳ thi hè id=5
   - Các bảng con (ca_thi, ca_thi_phong_thi, phan_cong_coi_thi, thi_sinh) bị xoá theo
     ON DELETE CASCADE của khoá ngoại.
   - khoa_hoc K15, K16, K17, K20, K21, K22 — chỉ xoá khi KHÔNG còn thí sinh nào dùng.
 Dòng bạn tự nhập sau khi nạp dữ liệu mẫu có id >= 1088 (ky_thi_mon_thi) hoặc mo_ta khác
 nên KHÔNG bị đụng tới.

 Trước khi chạy: mysqldump quanlykythi > backup_truoc_khi_go_du_lieu_mau.sql
 Chạy lại nhiều lần an toàn (lần sau không còn gì để xoá).
================================================================================
*/
USE `quanlykythi`;

-- 1) Xem trước: sẽ xoá bao nhiêu dòng (chỉ đọc)
SELECT 'ky_thi (mẫu)' AS bang, COUNT(*) AS so_dong
FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%'
UNION ALL
SELECT 'ky_thi_mon_thi (mẫu)', COUNT(*)
FROM `ky_thi_mon_thi` m
WHERE m.`id` BETWEEN 1001 AND 1087
  AND (m.`ky_thi_id` = 5
       OR m.`ky_thi_id` IN (SELECT `id` FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%'))
UNION ALL
SELECT 'thi_sinh (thuộc kỳ thi mẫu)', COUNT(*)
FROM `thi_sinh` t
JOIN `ca_thi` c ON c.`id` = t.`ca_thi_id`
WHERE c.`ky_thi_mon_thi_id` IN (
    SELECT m.`id` FROM `ky_thi_mon_thi` m
    WHERE m.`id` BETWEEN 1001 AND 1087
      AND (m.`ky_thi_id` = 5
           OR m.`ky_thi_id` IN (SELECT `id` FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%')));

-- 2) Xoá
START TRANSACTION;

DELETE FROM `ky_thi_mon_thi`
WHERE `id` BETWEEN 1001 AND 1087
  AND (`ky_thi_id` = 5
       OR `ky_thi_id` IN (SELECT `id` FROM (SELECT `id` FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%') x));

DELETE FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%';

DELETE FROM `khoa_hoc`
WHERE `ten_khoa_hoc` IN ('K15', 'K16', 'K17', 'K20', 'K21', 'K22')
  AND NOT EXISTS (SELECT 1 FROM `thi_sinh` t WHERE t.`khoa_hoc_id` = `khoa_hoc`.`id`);

COMMIT;

-- 3) Kiểm tra sau khi xoá (mong đợi: 0 dòng còn nhãn mẫu)
SELECT COUNT(*) AS ky_thi_mau_con_lai FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%';
SELECT `nam_hoc`, COUNT(*) AS so_ky_thi FROM `ky_thi` GROUP BY `nam_hoc` ORDER BY `nam_hoc`;
