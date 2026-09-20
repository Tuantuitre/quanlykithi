/*
================================================================================
 03_chuan_hoa_3nf.sql
 Mục tiêu: đưa toàn bộ CSDL `quanlykythi` về chuẩn 3NF thực sự (loại bỏ phụ thuộc
 bắc cầu còn sót lại), MÀ KHÔNG cần sửa bất kỳ file Java/Thymeleaf nào đang chạy.

 Vi phạm 3NF còn sót lại (trước migration này):
   1) thi_sinh.lop   (VARCHAR tự do)  =>  lop -> khoa_id  là phụ thuộc bắc cầu
      không được ràng buộc: "DTVT02" phải luôn suy ra khoa "DTVT", nhưng vì lưu
      chuỗi tự do nên hệ thống KHÔNG đảm bảo được điều đó (có thể gõ sai chính tả,
      hoặc lop/khoa_id lệch nhau mà không ai biết).
   2) nguoi_dung.lop (VARCHAR tự do) => vi phạm tương tự (dùng cho tài khoản
      SINH_VIEN trong tương lai, hiện dữ liệu đang toàn NULL).
   3) giang_vien.mon_giang_day_chinh (VARCHAR tự do) => phải luôn khớp với
      mon_thi.ten_mon để tính năng "loại trừ xung đột lợi ích" (không phân công
      giảng viên coi thi đúng môn họ dạy) hoạt động đúng, nhưng lưu dạng chuỗi nên
      không có gì ngăn giá trị bị gõ sai / không khớp mon_thi nào cả.

 Chiến lược migration (AN TOÀN - không đổi hành vi ứng dụng đang chạy):
   - Bước 1: thêm cột FK MỚI (lop_id, mon_giang_day_chinh_id) SONG SONG với cột
     chuỗi cũ. Cột chuỗi cũ GIỮ NGUYÊN để toàn bộ code Java/Thymeleaf hiện tại
     (entity, DTO, ~20 template .html, câu LIKE tìm kiếm theo lop...) không cần
     sửa gì vẫn chạy y hệt như trước.
   - Bước 2: backfill toàn bộ dữ liệu cũ vào cột FK mới bằng cách JOIN dữ liệu
     hiện có (đã kiểm chứng khớp 100% trên dữ liệu thật, xem báo cáo kèm theo).
   - Bước 3: tạo TRIGGER để mọi INSERT/UPDATE từ ĐÂY VỀ SAU (kể cả từ code Java
     hiện tại không hề biết tới cột lop_id) tự động tính lại cột FK cho khớp,
     nên tính đúng đắn được đảm bảo ở tầng CSDL vĩnh viễn, không phụ thuộc việc
     tầng ứng dụng có được sửa hay chưa.
   - Bước 4: dọn các ràng buộc trùng lặp (không liên quan 3NF nhưng là rác schema
     phát sinh do nhiều lần "ddl-auto=update" của Hibernate chồng lên SQL tay).

 Giai đoạn kế tiếp (KHÔNG nằm trong file này, xem PROMPT_CHUAN_HOA_3NF.md mục
 "Giai đoạn 2"): khi đã sẵn sàng, sửa entity Java dùng lop_id/monGiangDayChinhId
 làm nguồn sự thật duy nhất rồi DROP 2 cột chuỗi cũ — lúc đó mới thật sự xoá hết
 redundancy vật lý. Việc này CHẠM ~25 file (entity, DTO, service, 17 template
 .html) nên tách riêng, làm sau khi đã build & test được bằng Maven thật.
================================================================================
*/

USE `quanlykythi`;

-- ============================================================================
-- BƯỚC 1: Thêm cột FK song song
-- ============================================================================

ALTER TABLE `thi_sinh`
  ADD COLUMN `lop_id` bigint(20) DEFAULT NULL COMMENT 'FK chuẩn hoá song song với cột lop (chuỗi tự do) - xem 03_chuan_hoa_3nf.sql' AFTER `lop`,
  ADD KEY `fk_ts_lop` (`lop_id`),
  ADD CONSTRAINT `fk_ts_lop` FOREIGN KEY (`lop_id`) REFERENCES `lop` (`id`) ON DELETE SET NULL;

ALTER TABLE `nguoi_dung`
  ADD COLUMN `lop_id` bigint(20) DEFAULT NULL COMMENT 'FK chuẩn hoá song song với cột lop (chuỗi tự do) - xem 03_chuan_hoa_3nf.sql' AFTER `lop`,
  ADD KEY `fk_nd_lop` (`lop_id`),
  ADD CONSTRAINT `fk_nd_lop` FOREIGN KEY (`lop_id`) REFERENCES `lop` (`id`) ON DELETE SET NULL;

ALTER TABLE `giang_vien`
  ADD COLUMN `mon_giang_day_chinh_id` bigint(20) DEFAULT NULL COMMENT 'FK chuẩn hoá song song với cột mon_giang_day_chinh (chuỗi tự do) - xem 03_chuan_hoa_3nf.sql' AFTER `mon_giang_day_chinh`,
  ADD KEY `fk_gv_mongiangdaychinh` (`mon_giang_day_chinh_id`),
  ADD CONSTRAINT `fk_gv_mongiangdaychinh` FOREIGN KEY (`mon_giang_day_chinh_id`) REFERENCES `mon_thi` (`id`);

-- ============================================================================
-- BƯỚC 2: Backfill dữ liệu hiện có
--   (đã đối chiếu: 209/209 dòng thi_sinh khớp 100% theo (lop, khoa_id);
--    5/5 giá trị mon_giang_day_chinh khớp 100% với mon_thi.ten_mon;
--    nguoi_dung.lop hiện toàn NULL nên không có gì backfill)
-- ============================================================================

UPDATE `thi_sinh` t
  JOIN `lop` l ON l.ten_lop = t.lop AND l.khoa_id = t.khoa_id
  SET t.lop_id = l.id
WHERE t.lop IS NOT NULL;

UPDATE `nguoi_dung` n
  JOIN `lop` l ON l.ten_lop = n.lop AND (l.khoa_id = n.khoa_id OR n.khoa_id IS NULL)
  SET n.lop_id = l.id
WHERE n.lop IS NOT NULL;

UPDATE `giang_vien` g
  JOIN `mon_thi` m ON m.ten_mon = g.mon_giang_day_chinh
  SET g.mon_giang_day_chinh_id = m.id;

-- ============================================================================
-- BƯỚC 3: Trigger đồng bộ tự động cho dữ liệu MỚI (INSERT/UPDATE về sau)
--   - thi_sinh / nguoi_dung: nếu tên lớp chưa có trong danh mục `lop` cho đúng
--     khoa đó thì TỰ TẠO MỚI (đúng tinh thần "danh mục gợi ý" đã ghi trong
--     Lop.java - không chặn luồng import Excel với lớp mới phát sinh).
--   - giang_vien: mon_giang_day_chinh BẮT BUỘC phải khớp mon_thi đã tồn tại
--     (không tự tạo) vì đây là danh mục môn thi được kiểm soát chặt, dùng để
--     loại trừ xung đột lợi ích khi phân công coi thi -> sai lệch ở đây nguy
--     hiểm hơn nhiều so với sai lệch tên lớp.
-- ============================================================================

DELIMITER $$

DROP TRIGGER IF EXISTS `trg_thisinh_sync_lop_ins`$$
CREATE TRIGGER `trg_thisinh_sync_lop_ins` BEFORE INSERT ON `thi_sinh`
FOR EACH ROW
BEGIN
  DECLARE v_lop_id BIGINT DEFAULT NULL;
  IF NEW.lop IS NOT NULL AND NEW.khoa_id IS NOT NULL THEN
    SELECT id INTO v_lop_id FROM lop WHERE ten_lop = NEW.lop AND khoa_id = NEW.khoa_id LIMIT 1;
    IF v_lop_id IS NULL THEN
      INSERT INTO lop (ten_lop, khoa_id, created_at) VALUES (NEW.lop, NEW.khoa_id, NOW());
      SET v_lop_id = LAST_INSERT_ID();
    END IF;
    SET NEW.lop_id = v_lop_id;
  END IF;
END$$

DROP TRIGGER IF EXISTS `trg_thisinh_sync_lop_upd`$$
CREATE TRIGGER `trg_thisinh_sync_lop_upd` BEFORE UPDATE ON `thi_sinh`
FOR EACH ROW
BEGIN
  DECLARE v_lop_id BIGINT DEFAULT NULL;
  IF NEW.lop IS NOT NULL AND NEW.khoa_id IS NOT NULL
     AND (NEW.lop <> OLD.lop OR NEW.khoa_id <=> OLD.khoa_id = 0 OR OLD.lop_id IS NULL) THEN
    SELECT id INTO v_lop_id FROM lop WHERE ten_lop = NEW.lop AND khoa_id = NEW.khoa_id LIMIT 1;
    IF v_lop_id IS NULL THEN
      INSERT INTO lop (ten_lop, khoa_id, created_at) VALUES (NEW.lop, NEW.khoa_id, NOW());
      SET v_lop_id = LAST_INSERT_ID();
    END IF;
    SET NEW.lop_id = v_lop_id;
  ELSEIF NEW.lop IS NULL THEN
    SET NEW.lop_id = NULL;
  END IF;
END$$

DROP TRIGGER IF EXISTS `trg_nguoidung_sync_lop_ins`$$
CREATE TRIGGER `trg_nguoidung_sync_lop_ins` BEFORE INSERT ON `nguoi_dung`
FOR EACH ROW
BEGIN
  DECLARE v_lop_id BIGINT DEFAULT NULL;
  IF NEW.lop IS NOT NULL THEN
    SELECT id INTO v_lop_id FROM lop
      WHERE ten_lop = NEW.lop AND (NEW.khoa_id IS NULL OR khoa_id = NEW.khoa_id)
      LIMIT 1;
    SET NEW.lop_id = v_lop_id; -- không tự tạo cho nguoi_dung: khoa_id ở đây không
                                -- đáng tin (chỉ có ý nghĩa cho vai_tro=QUAN_LY)
  END IF;
END$$

DROP TRIGGER IF EXISTS `trg_nguoidung_sync_lop_upd`$$
CREATE TRIGGER `trg_nguoidung_sync_lop_upd` BEFORE UPDATE ON `nguoi_dung`
FOR EACH ROW
BEGIN
  DECLARE v_lop_id BIGINT DEFAULT NULL;
  IF NEW.lop IS NOT NULL AND (NEW.lop <> OLD.lop OR OLD.lop_id IS NULL) THEN
    SELECT id INTO v_lop_id FROM lop
      WHERE ten_lop = NEW.lop AND (NEW.khoa_id IS NULL OR khoa_id = NEW.khoa_id)
      LIMIT 1;
    SET NEW.lop_id = v_lop_id;
  ELSEIF NEW.lop IS NULL THEN
    SET NEW.lop_id = NULL;
  END IF;
END$$

DROP TRIGGER IF EXISTS `trg_giangvien_sync_mon_ins`$$
CREATE TRIGGER `trg_giangvien_sync_mon_ins` BEFORE INSERT ON `giang_vien`
FOR EACH ROW
BEGIN
  DECLARE v_mon_id BIGINT DEFAULT NULL;
  SELECT id INTO v_mon_id FROM mon_thi WHERE ten_mon = NEW.mon_giang_day_chinh LIMIT 1;
  IF v_mon_id IS NULL THEN
    SIGNAL SQLSTATE '45000'
      SET MESSAGE_TEXT = 'mon_giang_day_chinh phải khớp đúng tên 1 môn thi đã có trong bảng mon_thi (phân biệt hoa/thường và dấu)';
  END IF;
  SET NEW.mon_giang_day_chinh_id = v_mon_id;
END$$

DROP TRIGGER IF EXISTS `trg_giangvien_sync_mon_upd`$$
CREATE TRIGGER `trg_giangvien_sync_mon_upd` BEFORE UPDATE ON `giang_vien`
FOR EACH ROW
BEGIN
  DECLARE v_mon_id BIGINT DEFAULT NULL;
  IF NEW.mon_giang_day_chinh <> OLD.mon_giang_day_chinh OR OLD.mon_giang_day_chinh_id IS NULL THEN
    SELECT id INTO v_mon_id FROM mon_thi WHERE ten_mon = NEW.mon_giang_day_chinh LIMIT 1;
    IF v_mon_id IS NULL THEN
      SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'mon_giang_day_chinh phải khớp đúng tên 1 môn thi đã có trong bảng mon_thi (phân biệt hoa/thường và dấu)';
    END IF;
    SET NEW.mon_giang_day_chinh_id = v_mon_id;
  END IF;
END$$

DELIMITER ;

-- ============================================================================
-- BƯỚC 4: Dọn ràng buộc trùng lặp (rác schema, không phải lỗi 3NF nhưng nên dọn)
-- ============================================================================

-- nguoi_dung: 2 FOREIGN KEY khác tên nhưng cùng tham chiếu khoa_id -> khoa.id
ALTER TABLE `nguoi_dung` DROP FOREIGN KEY `FK5mbh0oqwdipdmdfvro6rxbs4v`;

-- ca_thi_phong_thi: 2 UNIQUE KEY khác tên nhưng cùng ràng buộc (ca_thi_id, phong_thi_id)
ALTER TABLE `ca_thi_phong_thi` DROP KEY `UKtp6mj0vsvtspsvdjnu5sjohah`;
