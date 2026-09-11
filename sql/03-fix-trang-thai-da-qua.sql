-- =====================================================================
-- FIX: trạng thái ca_thi / ky_thi phải khớp với logic ứng dụng
-- =====================================================================
-- Bối cảnh lỗi:
--   CaThi.getTrangThaiHienTai() (Java) trước đây chỉ trả CHUA_HOAN_THANH
--   mặc định khi "bây giờ" không nằm giữa [gio_bat_dau, gio_ket_thuc],
--   nên một ca thi đã diễn ra xong TỪ LÂU vẫn bị hiển thị "Chưa hoàn
--   thành" nếu không có ai vào sửa tay -> sai lệch với thực tế và với
--   ý nghĩa của cột trang_thai trong CSDL. Ví dụ trong dữ liệu hiện có:
--   ca_thi.id = 2 (ky_thi_mon_thi_id = 2, ngày thi 22/05/2026 hoặc
--   24/05/2026 tuỳ ca) vẫn đang lưu 'CHUA_HOAN_THANH' dù đã trôi qua.
--
--   Code (CaThi.getTrangThaiHienTai) đã được sửa để tính đúng. File
--   này sửa NỐT phần dữ liệu đang lưu trong CSDL cho khớp, và có thể
--   chạy lại bất cứ lúc nào (idempotent) vì chỉ dựa vào NOW()/CURDATE()
--   chứ không hard-code theo id — dùng làm script bảo trì định kỳ nếu
--   không muốn bật MySQL event scheduler (xem phần cuối file).
--
--   Song song đó, CaThiService.dongCacCaThiDaKetThuc() (Java) + một
--   @Scheduled job chạy mỗi 5 phút cũng tự làm việc này trong lúc ứng
--   dụng chạy, nên script này chủ yếu dùng để: (1) sửa ngay dữ liệu cũ
--   trước khi deploy code mới, (2) làm việc bảo trì thủ công nếu cần.
-- =====================================================================

USE `quanlykythi`;

-- ---------------------------------------------------------------------
-- 1) CA THI: ca thi nào đã qua giờ kết thúc (ngày thi + giờ kết thúc
--    < thời điểm hiện tại) nhưng chưa được đánh dấu HOAN_THANH thì ép
--    đóng. Không đụng tới ca thi chưa tới giờ kết thúc.
-- ---------------------------------------------------------------------
UPDATE `ca_thi` ct
JOIN `ky_thi_mon_thi` ktmt ON ktmt.`id` = ct.`ky_thi_mon_thi_id`
SET ct.`trang_thai` = 'HOAN_THANH',
    ct.`updated_at` = NOW()
WHERE ct.`trang_thai` <> 'HOAN_THANH'
  AND TIMESTAMP(ktmt.`ngay_thi`, ct.`gio_ket_thuc`) <= NOW();

-- ---------------------------------------------------------------------
-- 2) (Bổ sung, cùng gốc lỗi) KỲ THI: kỳ thi nào đã qua ngày kết thúc
--    nhưng vẫn còn ở NHAP/DANG_TO_CHUC thì chuyển DA_KET_THUC — khớp
--    đúng công thức đang dùng để HIỂN THỊ trong code
--    (KyThi.getTrangThaiThucTe()): hôm nay > ngày_kết_thúc -> DA_KET_THUC.
--    Bỏ qua kỳ thi đã DA_HUY (nếu có dùng trạng thái này).
-- ---------------------------------------------------------------------
UPDATE `ky_thi`
SET `trang_thai` = 'DA_KET_THUC',
    `updated_at` = NOW()
WHERE `trang_thai` NOT IN ('DA_KET_THUC', 'DA_HUY')
  AND `ngay_ket_thuc` < CURDATE();

-- ---------------------------------------------------------------------
-- Kiểm tra lại sau khi chạy (không bắt buộc) — phải KHÔNG còn dòng nào:
-- ---------------------------------------------------------------------
-- SELECT ct.id, ktmt.ngay_thi, ct.gio_ket_thuc, ct.trang_thai
-- FROM ca_thi ct JOIN ky_thi_mon_thi ktmt ON ktmt.id = ct.ky_thi_mon_thi_id
-- WHERE ct.trang_thai <> 'HOAN_THANH' AND TIMESTAMP(ktmt.ngay_thi, ct.gio_ket_thuc) <= NOW();
--
-- SELECT id, ngay_ket_thuc, trang_thai FROM ky_thi
-- WHERE trang_thai NOT IN ('DA_KET_THUC','DA_HUY') AND ngay_ket_thuc < CURDATE();


-- =====================================================================
-- TÙY CHỌN: MySQL EVENT chạy nền ở tầng CSDL, độc lập với ứng dụng
-- (chỉ cần nếu muốn CSDL tự "tự chữa" ngay cả khi không có traffic vào
-- app — bản thân ứng dụng đã có @Scheduled job làm việc này mỗi 5 phút
-- rồi nên phần này KHÔNG bắt buộc).
-- =====================================================================
-- SET GLOBAL event_scheduler = ON;
--
-- DELIMITER $$
-- CREATE EVENT IF NOT EXISTS `ev_dong_ca_thi_da_qua`
-- ON SCHEDULE EVERY 5 MINUTE
-- DO
-- BEGIN
--     UPDATE ca_thi ct
--     JOIN ky_thi_mon_thi ktmt ON ktmt.id = ct.ky_thi_mon_thi_id
--     SET ct.trang_thai = 'HOAN_THANH', ct.updated_at = NOW()
--     WHERE ct.trang_thai <> 'HOAN_THANH'
--       AND TIMESTAMP(ktmt.ngay_thi, ct.gio_ket_thuc) <= NOW();
--
--     UPDATE ky_thi
--     SET trang_thai = 'DA_KET_THUC', updated_at = NOW()
--     WHERE trang_thai NOT IN ('DA_KET_THUC', 'DA_HUY')
--       AND ngay_ket_thuc < CURDATE();
-- END$$
-- DELIMITER ;
