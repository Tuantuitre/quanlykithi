/*
SQLyog Community v13.3.0 (64 bit)
MySQL - 10.4.32-MariaDB : Database - quanlykythi
*********************************************************************
*/

/*!40101 SET NAMES utf8 */;

/*!40101 SET SQL_MODE=''*/;

/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
CREATE DATABASE /*!32312 IF NOT EXISTS*/`quanlykythi` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `quanlykythi`;

/*Table structure for table `ca_thi` */

DROP TABLE IF EXISTS `ca_thi`;

CREATE TABLE `ca_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ky_thi_mon_thi_id` bigint(20) NOT NULL,
  `gio_bat_dau` time NOT NULL,
  `gio_ket_thuc` time NOT NULL,
  `ghi_chu` varchar(500) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `trang_thai` varchar(30) NOT NULL DEFAULT 'CHUA_HOAN_THANH',
  PRIMARY KEY (`id`),
  KEY `fk_cathi_ktmt` (`ky_thi_mon_thi_id`),
  CONSTRAINT `fk_cathi_ktmt` FOREIGN KEY (`ky_thi_mon_thi_id`) REFERENCES `ky_thi_mon_thi` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_cathi_gio` CHECK (`gio_ket_thuc` > `gio_bat_dau`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `ca_thi` */

insert  into `ca_thi`(`id`,`ky_thi_mon_thi_id`,`gio_bat_dau`,`gio_ket_thuc`,`ghi_chu`,`created_at`,`updated_at`,`trang_thai`) values 
(1,1,'07:30:00','09:00:00','Ca 1 môn CSDL','2026-09-06 03:42:02','2026-09-07 13:54:23','HOAN_THANH'),
(2,2,'07:30:00','09:00:00','Ca 1 môn Lập trình Java','2026-09-06 03:42:02','2026-09-06 03:42:02','CHUA_HOAN_THANH'),
(3,6,'07:30:00','09:00:00',NULL,'2026-09-06 16:13:54','2026-09-06 16:13:54','CHUA_HOAN_THANH'),
(4,6,'09:30:00','11:00:00',NULL,'2026-09-06 16:13:54','2026-09-06 16:13:54','CHUA_HOAN_THANH');

/*Table structure for table `ca_thi_phong_thi` */

DROP TABLE IF EXISTS `ca_thi_phong_thi`;

CREATE TABLE `ca_thi_phong_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ca_thi_id` bigint(20) NOT NULL,
  `phong_thi_id` bigint(20) NOT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_cathi_phongthi` (`ca_thi_id`,`phong_thi_id`),
  UNIQUE KEY `UKtp6mj0vsvtspsvdjnu5sjohah` (`ca_thi_id`,`phong_thi_id`),
  KEY `fk_ctpt_phongthi` (`phong_thi_id`),
  CONSTRAINT `fk_ctpt_cathi` FOREIGN KEY (`ca_thi_id`) REFERENCES `ca_thi` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ctpt_phongthi` FOREIGN KEY (`phong_thi_id`) REFERENCES `phong_thi` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `ca_thi_phong_thi` */

insert  into `ca_thi_phong_thi`(`id`,`ca_thi_id`,`phong_thi_id`,`created_at`) values 
(1,1,1,'2026-09-06 03:42:02'),
(2,1,2,'2026-09-06 03:42:02'),
(3,2,4,'2026-09-06 03:42:02'),
(4,3,1,'2026-09-06 17:05:03'),
(5,3,2,'2026-09-06 18:02:23');

/*Table structure for table `giang_vien` */

DROP TABLE IF EXISTS `giang_vien`;

CREATE TABLE `giang_vien` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_gv` varchar(20) NOT NULL,
  `ho_ten` varchar(200) NOT NULL,
  `khoa` varchar(150) NOT NULL,
  `mon_giang_day_chinh` varchar(200) NOT NULL COMMENT 'Dùng để loại trừ xung đột lợi ích',
  `nguoi_dung_id` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `ma_gv` (`ma_gv`),
  KEY `fk_gv_nguoidung` (`nguoi_dung_id`),
  CONSTRAINT `fk_gv_nguoidung` FOREIGN KEY (`nguoi_dung_id`) REFERENCES `nguoi_dung` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `giang_vien` */

insert  into `giang_vien`(`id`,`ma_gv`,`ho_ten`,`khoa`,`mon_giang_day_chinh`,`nguoi_dung_id`,`created_at`,`updated_at`) values 
(1,'GV001','Nguyễn Văn Minh','Khoa CNTT','Cơ sở dữ liệu',2,'2026-09-06 03:42:02','2026-09-08 17:22:20'),
(2,'GV002','Trần Thị Lan','Khoa CNTT','Lập trình Java',3,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(3,'GV003','Lê Quốc Hùng','Khoa Toán','Giải tích',4,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(4,'GV004','Phạm Thị Thu Hương','Khoa Kinh tế','Kinh tế vi mô',5,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(5,'GV005','Hoàng Đức Thắng','Khoa CNTT','Mạng máy tính',6,'2026-09-06 03:42:02','2026-09-06 03:42:02');

/*Table structure for table `ky_thi` */

DROP TABLE IF EXISTS `ky_thi`;

CREATE TABLE `ky_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ten_ky_thi` varchar(300) NOT NULL,
  `nam_hoc` varchar(20) DEFAULT NULL,
  `hoc_ky` varchar(20) DEFAULT NULL COMMENT 'HOC_KY_1 | HOC_KY_2 | HOC_KY_HE',
  `loai_ky_thi` varchar(20) DEFAULT NULL COMMENT 'GIUA_KY | CUOI_KY',
  `dot` varchar(20) DEFAULT NULL COMMENT 'DOT_1 | DOT_2 | DOT_HE',
  `ngay_bat_dau` date NOT NULL,
  `ngay_ket_thuc` date NOT NULL,
  `trang_thai` enum('NHAP','DANG_TO_CHUC','DA_KET_THUC','DA_HUY') NOT NULL DEFAULT 'NHAP',
  `mo_ta` text DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `ly_do_huy` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_ky_thi_trang_thai` (`trang_thai`),
  CONSTRAINT `chk_kt_ngay` CHECK (`ngay_ket_thuc` >= `ngay_bat_dau`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `ky_thi` */

insert  into `ky_thi`(`id`,`ten_ky_thi`,`nam_hoc`,`hoc_ky`,`loai_ky_thi`,`dot`,`ngay_bat_dau`,`ngay_ket_thuc`,`trang_thai`,`mo_ta`,`created_at`,`updated_at`,`ly_do_huy`) values 
(1,'Thi cuối kỳ HK1 2025-2026','2025-2026','HOC_KY_1','CUOI_KY','DOT_1','2025-12-15','2025-12-28','DA_KET_THUC','Kỳ thi cuối học kỳ 1 năm học 2025-2026','2026-09-06 03:42:02','2026-09-06 03:42:02',NULL),
(2,'Thi cuối kỳ HK2 2025-2026','2025-2026','HOC_KY_2','CUOI_KY','DOT_1','2026-05-20','2026-06-05','DANG_TO_CHUC','Kỳ thi cuối học kỳ 2 năm học 2025-2026','2026-09-06 03:42:02','2026-09-08 16:58:03',NULL),
(3,'Thi cuối kỳ HK1 2026-2027','2026-2027','HOC_KY_1','CUOI_KY','DOT_1','2026-12-10','2026-12-25','NHAP','Kỳ thi cuối học kỳ 1 năm học 2026-2027','2026-09-06 03:42:02','2026-09-06 03:42:02',NULL),
(4,'Kỳ thi Giữa kỳ Tháng 10 năm 2026','2026-2027','HOC_KY_1','GIUA_KY','DOT_1','2026-10-01','2026-10-31','NHAP','Kỳ thi mẫu tháng 10','2026-09-06 16:13:54','2026-09-06 16:13:54',NULL),
(5,'Thi hè 2025-2026','2025-2026','HOC_KY_HE','CUOI_KY','DOT_HE','2026-07-01','2026-07-15','DA_KET_THUC','Kỳ thi hè năm học 2025-2026','2026-09-16 10:00:00','2026-09-16 10:00:00',NULL);

/*Table structure for table `ky_thi_mon_thi` */

DROP TABLE IF EXISTS `ky_thi_mon_thi`;

CREATE TABLE `ky_thi_mon_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ky_thi_id` bigint(20) NOT NULL,
  `mon_thi_id` bigint(20) NOT NULL,
  `ngay_thi` date NOT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_kythi_monthi` (`ky_thi_id`,`mon_thi_id`),
  KEY `fk_ktmt_monthi` (`mon_thi_id`),
  CONSTRAINT `fk_ktmt_kythi` FOREIGN KEY (`ky_thi_id`) REFERENCES `ky_thi` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ktmt_monthi` FOREIGN KEY (`mon_thi_id`) REFERENCES `mon_thi` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `ky_thi_mon_thi` */

insert  into `ky_thi_mon_thi`(`id`,`ky_thi_id`,`mon_thi_id`,`ngay_thi`,`created_at`) values 
(1,2,1,'2026-05-22','2026-09-06 03:42:02'),
(2,2,2,'2026-05-24','2026-09-06 03:42:02'),
(3,2,3,'2026-05-26','2026-09-06 03:42:02'),
(4,2,4,'2026-05-28','2026-09-06 03:42:02'),
(5,2,5,'2026-06-01','2026-09-06 03:42:02'),
(6,4,6,'2026-10-15','2026-09-06 16:13:54'),
(7,4,7,'2026-10-16','2026-09-06 16:13:54');

/*Table structure for table `lich_su_import` */

DROP TABLE IF EXISTS `lich_su_import`;

CREATE TABLE `lich_su_import` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ten_file` varchar(500) NOT NULL,
  `nguoi_thuc_hien` varchar(200) DEFAULT NULL,
  `thoi_gian` datetime NOT NULL DEFAULT current_timestamp(),
  `so_ban_ghi` int(11) DEFAULT 0,
  `ket_qua` enum('THANH_CONG','THAT_BAI') NOT NULL,
  `ghi_chu` text DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `lich_su_import` */

/*Table structure for table `mon_thi` */

DROP TABLE IF EXISTS `mon_thi`;

CREATE TABLE `mon_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_mon` varchar(20) NOT NULL,
  `ten_mon` varchar(200) NOT NULL,
  `thoi_luong_phut` int(11) NOT NULL DEFAULT 90 COMMENT 'Thời lượng thi (phút)',
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `ma_mon` (`ma_mon`),
  CONSTRAINT `chk_mon_thoiluong` CHECK (`thoi_luong_phut` > 0)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `mon_thi` */

insert  into `mon_thi`(`id`,`ma_mon`,`ten_mon`,`thoi_luong_phut`,`created_at`,`updated_at`) values 
(1,'CSDL','Cơ sở dữ liệu',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(2,'LTJ','Lập trình Java',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(3,'GT','Giải tích',120,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(4,'KTVM','Kinh tế vi mô',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(5,'MMT','Mạng máy tính',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(6,'INT3110','Kiểm thử phần mềm',90,'2026-09-06 16:10:00','2026-09-06 16:10:00'),
(7,'INT3220','Trí tuệ nhân tạo',120,'2026-09-06 16:10:00','2026-09-06 16:10:00');

/*Table structure for table `nguoi_dung` */

DROP TABLE IF EXISTS `nguoi_dung`;

CREATE TABLE `nguoi_dung` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_nd` varchar(50) DEFAULT NULL COMMENT 'Mã SV / GV / Admin',
  `ho_ten` varchar(200) NOT NULL,
  `ngay_sinh` date DEFAULT NULL,
  `lop` varchar(50) DEFAULT NULL,
  `email` varchar(150) NOT NULL,
  `mat_khau` varchar(255) NOT NULL COMMENT 'BCrypt hash',
  `vai_tro` enum('ADMIN','GIANG_VIEN','SINH_VIEN') NOT NULL DEFAULT 'SINH_VIEN',
  `kich_hoat` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `ma_nd` (`ma_nd`)
) ENGINE=InnoDB AUTO_INCREMENT=76 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `nguoi_dung` */

insert  into `nguoi_dung`(`id`,`ma_nd`,`ho_ten`,`ngay_sinh`,`lop`,`email`,`mat_khau`,`vai_tro`,`kich_hoat`,`created_at`,`updated_at`) values 
(1,'AD01','Cán bộ Admin',NULL,NULL,'admin@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','ADMIN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(2,'GV001','Nguyễn Văn Minh',NULL,NULL,'nguyenvanminh@eaut.edu.vn','$2a$10$ACYs9iqywc4tBT6lCXu.2.cyrJJLQOfaD7Hv4MGmx.nf8t9mhyhXq','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-09 16:40:57'),
(3,'GV002','Trần Thị Lan',NULL,NULL,'tranthilan@eaut.edu.vn','$2a$10$SiNR47eczH.SSw9.hAkN2.GQoJ6nKl5r.alyaiBJzjD.I71/IX8PS','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-09 16:40:57'),
(4,'GV003','Lê Quốc Hùng',NULL,NULL,'lequochung@eaut.edu.vn','$2a$10$MyeAJy7oiCZYvwz3Ui0yyO1MAjhf0RWRhQ1BW/gJec1j./vB.wedS','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-09 16:40:57'),
(5,'GV004','Phạm Thị Thu Hương',NULL,NULL,'phamthuhuong@eaut.edu.vn','$2a$10$nMWIqVPGWKIwzDzhZYmpkeEnNhAMpmQM/LjYPUNn8T.YPewJjR/z.','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-09 16:40:57'),
(6,'GV005','Hoàng Đức Thắng',NULL,NULL,'hoangducthang@eaut.edu.vn','$2a$10$Q4WkOKybfGQklNiyxk47AOqr.lk2UMtSmZnigQ9JksNTTyEs4BymW','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-09 16:40:57'),
(7,'SV001','Nguyễn Văn An','2004-01-01','CNTT01','sv1@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(8,'SV002','Trần Thị Bình','2004-01-01','CNTT01','sv2@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(9,'SV003','Lê Hữu Cường','2004-01-01','CNTT01','sv3@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(10,'SV004','Phạm Ngọc Dung','2004-01-01','CNTT01','sv4@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(11,'SV005','Hoàng Minh Đạt','2004-01-01','CNTT01','sv5@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(12,'SV006','Huỳnh Thị Giang','2004-01-01','CNTT01','sv6@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(13,'SV007','Phan Quốc Hải','2004-01-01','CNTT01','sv7@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(14,'SV008','Vũ Thu Hà','2004-01-01','CNTT01','sv8@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(15,'SV009','Võ Anh Hùng','2004-01-01','CNTT01','sv9@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(16,'SV010','Đặng Thị Hương','2004-01-01','CNTT01','sv10@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(17,'SV011','Bùi Công Khang','2004-01-01','CNTT01','sv11@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(18,'SV012','Đỗ Thanh Lan','2004-01-01','CNTT01','sv12@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(19,'SV013','Hồ Xuân Long','2004-01-01','CNTT01','sv13@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(20,'SV014','Ngô Thị Linh','2004-01-01','CNTT01','sv14@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(21,'SV015','Dương Tiến Minh','2004-01-01','CNTT01','sv15@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(22,'SV016','Lý Thị My','2004-01-01','CNTT01','sv16@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(23,'SV017','Đinh Văn Nam','2004-01-01','CNTT01','sv17@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(24,'SV018','Trương Ngọc Nga','2004-01-01','CNTT01','sv18@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(25,'SV019','Đoàn Hữu Nhân','2004-01-01','CNTT01','sv19@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:14'),
(26,'SV020','Mai Thị Nhi','2004-01-01','CNTT01','sv20@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(27,'SV021','Nguyễn Đức Oanh','2004-01-01','CNTT01','sv21@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(28,'SV022','Trần Quốc Phong','2004-01-01','CNTT01','sv22@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(29,'SV023','Lê Thị Phương','2004-01-01','CNTT01','sv23@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(30,'SV024','Phạm Văn Quân','2004-01-01','CNTT01','sv24@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(31,'SV025','Hoàng Thị Quỳnh','2004-01-01','CNTT01','sv25@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(32,'SV026','Huỳnh Công Sơn','2004-05-15','CNTT02','sv26@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(33,'SV027','Phan Thị Thảo','2004-05-15','CNTT02','sv27@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(34,'SV028','Vũ Đăng Tài','2004-05-15','CNTT02','sv28@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(35,'SV029','Võ Thị Thanh','2004-05-15','CNTT02','sv29@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(36,'SV030','Đặng Minh Thắng','2004-05-15','CNTT02','sv30@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(37,'SV031','Bùi Thị Trang','2004-05-15','CNTT02','sv31@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(38,'SV032','Đỗ Anh Trung','2004-05-15','CNTT02','sv32@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(39,'SV033','Hồ Văn Tuấn','2004-05-15','CNTT02','sv33@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(40,'SV034','Ngô Thị Vân','2004-05-15','CNTT02','sv34@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(41,'SV035','Dương Hữu Vinh','2004-05-15','CNTT02','sv35@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(42,'SV036','Lý Thị Yến','2004-05-15','CNTT02','sv36@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(43,'SV037','Đinh Quốc Bảo','2004-05-15','CNTT02','sv37@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(44,'SV038','Trương Thị Châu','2004-05-15','CNTT02','sv38@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(45,'SV039','Đoàn Văn Đông','2004-05-15','CNTT02','sv39@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(46,'SV040','Mai Ngọc Duyên','2004-05-15','CNTT02','sv40@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(47,'SV041','Nguyễn Hữu Khoa','2004-05-15','CNTT02','sv41@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(48,'SV042','Trần Thị Kiều','2004-05-15','CNTT02','sv42@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(49,'SV043','Lê Công Lâm','2004-05-15','CNTT02','sv43@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(50,'SV044','Phạm Thị Loan','2004-05-15','CNTT02','sv44@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(51,'SV045','Hoàng Văn Lộc','2004-05-15','CNTT02','sv45@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(52,'SV046','Huỳnh Thị Mến','2004-05-15','CNTT02','sv46@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(53,'SV047','Phan Đức Nghĩa','2004-05-15','CNTT02','sv47@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(54,'SV048','Vũ Thị Nguyệt','2004-05-15','CNTT02','sv48@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(55,'SV049','Võ Văn Phúc','2004-05-15','CNTT02','sv49@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15'),
(56,'SV050','Đặng Thị Thu','2004-05-15','CNTT02','sv50@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','SINH_VIEN',1,'2026-09-06 03:42:02','2026-09-06 08:00:15');

/*Table structure for table `phan_cong_coi_thi` */

DROP TABLE IF EXISTS `phan_cong_coi_thi`;

CREATE TABLE `phan_cong_coi_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `giang_vien_id` bigint(20) NOT NULL,
  `ca_thi_id` bigint(20) NOT NULL,
  `phong_thi_id` bigint(20) NOT NULL,
  `vai_tro` varchar(50) NOT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `ly_do` text DEFAULT NULL,
  `trang_thai` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_pcct_phongthi` (`phong_thi_id`),
  KEY `idx_phan_cong_ca_thi` (`ca_thi_id`),
  KEY `idx_phan_cong_giang_vien` (`giang_vien_id`),
  CONSTRAINT `fk_pcct_cathi` FOREIGN KEY (`ca_thi_id`) REFERENCES `ca_thi` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_pcct_giangvien` FOREIGN KEY (`giang_vien_id`) REFERENCES `giang_vien` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_pcct_phongthi` FOREIGN KEY (`phong_thi_id`) REFERENCES `phong_thi` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `phan_cong_coi_thi` */

insert  into `phan_cong_coi_thi`(`id`,`giang_vien_id`,`ca_thi_id`,`phong_thi_id`,`vai_tro`,`created_at`,`ly_do`,`trang_thai`) values 
(7,1,3,1,'GIAM_THI_1','2026-09-08 10:46:26',NULL,'CHUA_XAC_NHAN');

/*Table structure for table `phong_thi` */

DROP TABLE IF EXISTS `phong_thi`;

CREATE TABLE `phong_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ten_phong` varchar(50) NOT NULL,
  `suc_chua` int(11) NOT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `ten_phong` (`ten_phong`),
  CONSTRAINT `chk_phong_succhua` CHECK (`suc_chua` > 0)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `phong_thi` */

insert  into `phong_thi`(`id`,`ten_phong`,`suc_chua`,`created_at`,`updated_at`) values 
(1,'A101',60,'2026-09-06 03:42:02','2026-09-06 19:23:36'),
(2,'A102',50,'2026-09-06 03:42:02','2026-09-06 19:23:42'),
(3,'A103',25,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(4,'B201',35,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(5,'B202',35,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(6,'B203',30,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(7,'C301',40,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(8,'C302',40,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(9,'P.101-A2',40,'2026-09-06 16:13:54','2026-09-06 16:13:54'),
(10,'P.102-A2',45,'2026-09-06 16:13:54','2026-09-06 16:13:54'),
(11,'P.201-A2',60,'2026-09-06 16:13:54','2026-09-06 16:13:54');

/*Table structure for table `thi_sinh` */

DROP TABLE IF EXISTS `thi_sinh`;

CREATE TABLE `thi_sinh` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_sv` varchar(20) NOT NULL,
  `ho_ten` varchar(200) NOT NULL,
  `ngay_sinh` date DEFAULT NULL,
  `lop` varchar(50) DEFAULT NULL,
  `sbd` varchar(20) DEFAULT NULL COMMENT 'Số báo danh',
  `so_thu_tu_phong` int(11) DEFAULT NULL COMMENT 'Số thứ tự trong phòng',
  `ca_thi_id` bigint(20) NOT NULL,
  `phong_thi_id` bigint(20) DEFAULT NULL,
  `trang_thai` enum('BINH_THUONG','CAM_THI') NOT NULL DEFAULT 'BINH_THUONG',
  `ly_do_cam_thi` varchar(255) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_masv_cathi` (`ma_sv`,`ca_thi_id`),
  KEY `fk_ts_phongthi` (`phong_thi_id`),
  KEY `idx_thi_sinh_ca_thi` (`ca_thi_id`),
  CONSTRAINT `fk_ts_cathi` FOREIGN KEY (`ca_thi_id`) REFERENCES `ca_thi` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ts_phongthi` FOREIGN KEY (`phong_thi_id`) REFERENCES `phong_thi` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `thi_sinh` */

insert  into `thi_sinh`(`id`,`ma_sv`,`ho_ten`,`ngay_sinh`,`lop`,`sbd`,`so_thu_tu_phong`,`ca_thi_id`,`phong_thi_id`,`trang_thai`,`ly_do_cam_thi`,`created_at`,`updated_at`) values 
(2,'SV001','Nguyễn Văn An','2004-01-01','CNTT01',NULL,NULL,1,1,'CAM_THI',NULL,'2026-09-06 07:28:02','2026-09-08 17:23:17'),
(5,'SV002','Trần Thị Bình','2004-01-01','CNTT01',NULL,NULL,1,1,'BINH_THUONG',NULL,'2026-09-06 09:17:17','2026-09-06 09:17:17');

/*Table structure for table `thong_bao` */

DROP TABLE IF EXISTS `thong_bao`;

CREATE TABLE `thong_bao` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `da_doc` bit(1) NOT NULL,
  `loai_thong_bao` enum('HE_THONG','PHAN_CONG','TRANG_THAI_CA_THI','HOAT_DONG_CRUD') NOT NULL,
  `noi_dung` text DEFAULT NULL,
  `tieu_de` varchar(255) NOT NULL,
  `nguoi_dung_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FK2883elhrppa005tc6cla0sm6y` (`nguoi_dung_id`),
  CONSTRAINT `FK2883elhrppa005tc6cla0sm6y` FOREIGN KEY (`nguoi_dung_id`) REFERENCES `nguoi_dung` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

/*Data for the table `thong_bao` */

insert  into `thong_bao`(`id`,`created_at`,`da_doc`,`loai_thong_bao`,`noi_dung`,`tieu_de`,`nguoi_dung_id`) values 
(1,'2026-09-08 16:57:28.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(2,'2026-09-08 16:57:40.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(3,'2026-09-08 17:06:23.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(4,'2026-09-08 17:06:32.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(5,'2026-09-08 17:22:20.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(6,'2026-09-08 17:23:10.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(7,'2026-09-08 17:23:17.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1);

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;
