/*
================================================================================
 06_xoa_du_lieu_mau_5_nam.sql — xoá SẠCH dữ liệu mẫu do 06_du_lieu_mau_5_nam.sql nạp.

 Nhận diện phần bị xoá:
   - ky_thi có mo_ta bắt đầu bằng '[DEMO-5NAM]'
   - ky_thi_mon_thi.id 1001..1999 (gồm cả phần lấp vào kỳ thi hè id=5 — chính kỳ thi id=5
     vẫn được giữ, chỉ bị bỏ các môn/ca mẫu)
   Các bảng con (ca_thi, ca_thi_phong_thi, phan_cong_coi_thi, thi_sinh) bị xoá theo
   ON DELETE CASCADE của khoá ngoại.
   - Khoá học K15, K16, K17, K20, K21, K22: chỉ xoá nếu không còn thí sinh nào dùng.

 KHÔNG đụng: kỳ thi id=1,3,4 và mọi dữ liệu thật. Chạy lại nhiều lần an toàn.
================================================================================
*/
USE `quanlykythi`;

START TRANSACTION;

DELETE FROM `ky_thi_mon_thi` WHERE `id` BETWEEN 1001 AND 1999;
DELETE FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%';

DELETE FROM `khoa_hoc`
WHERE `ten_khoa_hoc` IN ('K15', 'K16', 'K17', 'K20', 'K21', 'K22')
  AND NOT EXISTS (SELECT 1 FROM `thi_sinh` t WHERE t.`khoa_hoc_id` = `khoa_hoc`.`id`);

COMMIT;

-- Kiểm tra sau khi xoá (mong đợi: 0 dòng còn nhãn demo)
SELECT COUNT(*) AS ky_thi_demo_con_lai FROM `ky_thi` WHERE `mo_ta` LIKE '[DEMO-5NAM]%';
