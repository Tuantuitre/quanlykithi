/*
================================================================================
 05_drop_cot_chuoi_cu.sql
 Giai đoạn 2 - HOÀN TẤT chuẩn hoá 3NF: xoá vật lý các cột chuỗi dư thừa.

 CHỈ chạy file này SAU KHI đã deploy bản code Java tương ứng (entity ThiSinh,
 NguoiDung, GiangVien đã chuyển "lop"/"monGiangDayChinh" sang @Transient + quan hệ
 FK lopRef/monGiangDayChinhRef - xem entity/support/ChuanHoaResolver.java). Nếu chạy
 file này trước khi deploy code mới, ứng dụng cũ (đang đọc/ghi cột "lop" trực tiếp
 qua Hibernate) sẽ lỗi ngay lập tức (cột không còn tồn tại).

 Sau file này:
   - thi_sinh, nguoi_dung: chỉ còn lop_id (FK) + lop_nhap_tay (dự phòng, chỉ có giá trị
     khi lop_id không resolve được - vd Khoa để trống lúc import Excel, xem comment cột)
     - không còn cột lop (chuỗi tự do, không ràng buộc gì).
   - giang_vien: chỉ còn mon_giang_day_chinh_id (FK, NOT NULL), không còn cột
     mon_giang_day_chinh (chuỗi).
   - 6 trigger ở 03_chuan_hoa_3nf.sql bị xoá (vô nghĩa vì cột nguồn không còn) -
     việc đồng bộ nay do @PrePersist/@PreUpdate/@PostLoad trong entity đảm nhiệm.
================================================================================
*/

USE `quanlykythi`;

-- Xoá trigger của Phase 1 (đồng bộ nay chuyển sang tầng Java)
DROP TRIGGER IF EXISTS `trg_thisinh_sync_lop_ins`;
DROP TRIGGER IF EXISTS `trg_thisinh_sync_lop_upd`;
DROP TRIGGER IF EXISTS `trg_nguoidung_sync_lop_ins`;
DROP TRIGGER IF EXISTS `trg_nguoidung_sync_lop_upd`;
DROP TRIGGER IF EXISTS `trg_giangvien_sync_mon_ins`;
DROP TRIGGER IF EXISTS `trg_giangvien_sync_mon_upd`;

-- giang_vien.mon_giang_day_chinh_id phải chắc chắn 100% đã filled trước khi NOT NULL
-- (đã xác nhận 15/15 ở Phase 1, nhưng kiểm tra lại cho an toàn ở môi trường khác)
-- Nếu dòng dưới trả về > 0, DỪNG LẠI, không chạy tiếp phần ALTER bên dưới.
SELECT COUNT(*) AS gv_con_thieu_mon_giang_day_chinh_id
FROM giang_vien WHERE mon_giang_day_chinh_id IS NULL;

ALTER TABLE `thi_sinh`
  DROP COLUMN `lop`,
  ADD COLUMN `lop_nhap_tay` varchar(50) DEFAULT NULL
    COMMENT 'Chỉ có giá trị khi lop_id không resolve được (chưa rõ Khoa / tên lớp không khớp danh mục) - giữ nguyên chuỗi đã nhập để không mất dữ liệu; không vi phạm 3NF vì luôn NULL khi lop_id đã có giá trị (không trùng lặp dữ liệu)'
    AFTER `lop_id`;

ALTER TABLE `nguoi_dung`
  DROP COLUMN `lop`,
  ADD COLUMN `lop_nhap_tay` varchar(50) DEFAULT NULL
    COMMENT 'Xem comment cùng tên ở bảng thi_sinh'
    AFTER `lop_id`;

ALTER TABLE `giang_vien`
  MODIFY COLUMN `mon_giang_day_chinh_id` bigint(20) NOT NULL,
  DROP COLUMN `mon_giang_day_chinh`;
