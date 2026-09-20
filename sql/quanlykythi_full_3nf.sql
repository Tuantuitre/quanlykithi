/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19  Distrib 10.11.14-MariaDB, for debian-linux-gnu (x86_64)
--
-- Host: localhost    Database: quanlykythi
-- ------------------------------------------------------
-- Server version	10.11.14-MariaDB-0ubuntu0.24.04.1

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `quanlykythi`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `quanlykythi` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;

USE `quanlykythi`;

--
-- Table structure for table `ca_thi`
--

DROP TABLE IF EXISTS `ca_thi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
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
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ca_thi`
--

LOCK TABLES `ca_thi` WRITE;
/*!40000 ALTER TABLE `ca_thi` DISABLE KEYS */;
INSERT INTO `ca_thi` VALUES
(3,6,'07:30:00','09:00:00',NULL,'2026-09-06 16:13:54','2026-09-06 16:13:54','CHUA_HOAN_THANH'),
(4,6,'09:30:00','11:00:00',NULL,'2026-09-06 16:13:54','2026-09-06 16:13:54','CHUA_HOAN_THANH'),
(7,9,'07:30:00','09:00:00','Ca thi chính thức','2026-09-10 13:33:37','2026-09-10 13:33:37','HOAN_THANH'),
(8,10,'07:30:00','09:00:00','Ca thi chính thức','2026-09-10 13:33:37','2026-09-10 13:33:37','HOAN_THANH'),
(9,11,'07:30:00','09:30:00','Ca thi chính thức','2026-09-10 13:33:37','2026-09-10 13:33:37','HOAN_THANH'),
(10,12,'07:30:00','09:00:00','Ca thi chính thức','2026-09-10 13:33:37','2026-09-10 13:33:37','HOAN_THANH'),
(11,13,'07:30:00','09:00:00','Ca thi chính thức','2026-09-10 13:33:37','2026-09-10 13:33:37','HOAN_THANH'),
(12,7,'07:30:00','09:30:00','Ca thi chinh thuc','2026-09-11 15:07:16','2026-09-11 15:07:16','CHUA_HOAN_THANH'),
(13,14,'07:30:00','09:00:00','Ca thi hè (thi lại) - đã hoàn thành','2026-09-17 09:15:00','2026-09-17 09:15:00','HOAN_THANH'),
(14,15,'07:30:00','09:00:00','Ca thi hè (thi lại) - đã hoàn thành','2026-09-17 09:15:00','2026-09-17 09:15:00','HOAN_THANH'),
(15,16,'07:30:00','09:00:00','Ca thi hè (thi lại) - đã hoàn thành','2026-09-17 09:15:00','2026-09-17 09:15:00','HOAN_THANH');
/*!40000 ALTER TABLE `ca_thi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ca_thi_phong_thi`
--

DROP TABLE IF EXISTS `ca_thi_phong_thi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ca_thi_phong_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ca_thi_id` bigint(20) NOT NULL,
  `phong_thi_id` bigint(20) NOT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_cathi_phongthi` (`ca_thi_id`,`phong_thi_id`),
  KEY `fk_ctpt_phongthi` (`phong_thi_id`),
  CONSTRAINT `fk_ctpt_cathi` FOREIGN KEY (`ca_thi_id`) REFERENCES `ca_thi` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ctpt_phongthi` FOREIGN KEY (`phong_thi_id`) REFERENCES `phong_thi` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ca_thi_phong_thi`
--

LOCK TABLES `ca_thi_phong_thi` WRITE;
/*!40000 ALTER TABLE `ca_thi_phong_thi` DISABLE KEYS */;
INSERT INTO `ca_thi_phong_thi` VALUES
(4,3,1,'2026-09-06 17:05:03'),
(5,3,2,'2026-09-06 18:02:23'),
(6,7,1,'2026-09-10 13:33:37'),
(7,7,2,'2026-09-10 13:33:37'),
(8,8,4,'2026-09-10 13:33:37'),
(9,8,5,'2026-09-10 13:33:37'),
(10,9,7,'2026-09-10 13:33:38'),
(11,9,8,'2026-09-10 13:33:38'),
(12,10,9,'2026-09-10 13:33:38'),
(13,10,10,'2026-09-10 13:33:38'),
(14,11,11,'2026-09-10 13:33:38'),
(15,11,6,'2026-09-10 13:33:38'),
(16,4,4,'2026-09-11 14:46:53'),
(17,4,5,'2026-09-11 14:46:53'),
(22,12,9,'2026-09-11 15:07:16'),
(23,12,10,'2026-09-11 15:07:16'),
(24,13,3,'2026-09-17 09:15:00'),
(25,14,6,'2026-09-17 09:15:00'),
(26,15,7,'2026-09-17 09:15:00');
/*!40000 ALTER TABLE `ca_thi_phong_thi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `giang_vien`
--

DROP TABLE IF EXISTS `giang_vien`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `giang_vien` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_gv` varchar(20) NOT NULL,
  `ho_ten` varchar(200) NOT NULL,
  `mon_giang_day_chinh_id` bigint(20) NOT NULL,
  `nguoi_dung_id` bigint(20) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `khoa_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `ma_gv` (`ma_gv`),
  KEY `fk_gv_nguoidung` (`nguoi_dung_id`),
  KEY `fk_gv_khoa` (`khoa_id`),
  KEY `fk_gv_mongiangdaychinh` (`mon_giang_day_chinh_id`),
  CONSTRAINT `fk_gv_khoa` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`),
  CONSTRAINT `fk_gv_mongiangdaychinh` FOREIGN KEY (`mon_giang_day_chinh_id`) REFERENCES `mon_thi` (`id`),
  CONSTRAINT `fk_gv_nguoidung` FOREIGN KEY (`nguoi_dung_id`) REFERENCES `nguoi_dung` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=23 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `giang_vien`
--

LOCK TABLES `giang_vien` WRITE;
/*!40000 ALTER TABLE `giang_vien` DISABLE KEYS */;
INSERT INTO `giang_vien` VALUES
(1,'GV001','Nguyễn Văn Minh',1,2,'2026-09-06 03:42:02','2026-09-19 11:00:23',1),
(2,'GV002','Trần Thị Lan',2,3,'2026-09-06 03:42:02','2026-09-19 11:00:23',1),
(3,'GV003','Lê Quốc Hùng',3,4,'2026-09-06 03:42:02','2026-09-19 11:00:23',2),
(4,'GV004','Phạm Thị Thu Hương',4,5,'2026-09-06 03:42:02','2026-09-19 11:00:23',3),
(5,'GV005','Hoàng Đức Thắng',5,6,'2026-09-06 03:42:02','2026-09-19 11:00:23',1),
(13,'GV006','Vũ Thị Ngọc Anh',1,76,'2026-09-10 13:33:37','2026-09-19 11:00:23',1),
(14,'GV007','Đặng Văn Hòa',2,77,'2026-09-10 13:33:37','2026-09-19 11:00:23',1),
(15,'GV008','Bùi Thị Kim Oanh',3,78,'2026-09-10 13:33:37','2026-09-19 11:00:23',2),
(16,'GV009','Đỗ Quang Huy',4,79,'2026-09-10 13:33:37','2026-09-19 11:00:23',3),
(17,'GV010','Ngô Thị Bích Ngọc',5,80,'2026-09-10 13:33:37','2026-09-19 11:00:23',1),
(18,'GV011','Dương Văn Phúc',1,81,'2026-09-10 13:33:37','2026-09-19 11:00:23',1),
(19,'GV012','Lý Thị Thu Trang',2,82,'2026-09-10 13:33:37','2026-09-19 11:00:23',1),
(20,'GV013','Đinh Văn Sơn',3,83,'2026-09-10 13:33:37','2026-09-19 11:00:23',2),
(21,'GV014','Trương Thị Mai Linh',4,84,'2026-09-10 13:33:37','2026-09-19 11:00:23',3),
(22,'GV015','Đoàn Văn Khánh',5,85,'2026-09-10 13:33:37','2026-09-19 11:00:23',1);
/*!40000 ALTER TABLE `giang_vien` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khoa`
--

DROP TABLE IF EXISTS `khoa`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `khoa` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `ma_khoa` varchar(20) NOT NULL,
  `ten_khoa` varchar(150) NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_io0jg1ob71djaf0de6wc7og6k` (`ma_khoa`)
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khoa`
--

LOCK TABLES `khoa` WRITE;
/*!40000 ALTER TABLE `khoa` DISABLE KEYS */;
INSERT INTO `khoa` VALUES
(1,NULL,'CNTT','Công nghệ thông tin',NULL),
(2,NULL,'DTVT','Điện tử - Viễn thông',NULL),
(3,NULL,'KTE','Kinh tế',NULL),
(4,NULL,'NN','Ngoại ngữ','2026-09-16 19:56:29.000000');
/*!40000 ALTER TABLE `khoa` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `khoa_hoc`
--

DROP TABLE IF EXISTS `khoa_hoc`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `khoa_hoc` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `nam_bat_dau` int(11) DEFAULT NULL,
  `ten_khoa_hoc` varchar(50) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_ng8ipnva1w0g074ebq7jaklrc` (`ten_khoa_hoc`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `khoa_hoc`
--

LOCK TABLES `khoa_hoc` WRITE;
/*!40000 ALTER TABLE `khoa_hoc` DISABLE KEYS */;
INSERT INTO `khoa_hoc` VALUES
(1,NULL,2021,'K18'),
(2,NULL,2022,'K19');
/*!40000 ALTER TABLE `khoa_hoc` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ky_thi`
--

DROP TABLE IF EXISTS `ky_thi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `ky_thi` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ten_ky_thi` varchar(300) NOT NULL,
  `ngay_bat_dau` date NOT NULL,
  `ngay_ket_thuc` date NOT NULL,
  `trang_thai` enum('NHAP','DANG_TO_CHUC','DA_KET_THUC','DA_HUY') NOT NULL DEFAULT 'NHAP',
  `mo_ta` text DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `ly_do_huy` text DEFAULT NULL,
  `dot` enum('DOT_1','DOT_2','DOT_HE') DEFAULT NULL,
  `hoc_ky` enum('HOC_KY_1','HOC_KY_2','HOC_KY_HE') DEFAULT NULL,
  `loai_ky_thi` enum('GIUA_KY','CUOI_KY') DEFAULT NULL,
  `nam_hoc` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_ky_thi_trang_thai` (`trang_thai`),
  CONSTRAINT `chk_kt_ngay` CHECK (`ngay_ket_thuc` >= `ngay_bat_dau`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ky_thi`
--

LOCK TABLES `ky_thi` WRITE;
/*!40000 ALTER TABLE `ky_thi` DISABLE KEYS */;
INSERT INTO `ky_thi` VALUES
(1,'Thi cuối kỳ HK1 2025-2026','2025-12-15','2025-12-28','DA_KET_THUC','Kỳ thi cuối học kỳ 1 năm học 2025-2026','2026-09-06 03:42:02','2026-09-16 13:44:31',NULL,'DOT_1','HOC_KY_1','CUOI_KY','2025-2026'),
(3,'Thi cuối kỳ HK1 2026-2027','2026-12-10','2026-12-25','NHAP','Kỳ thi cuối học kỳ 1 năm học 2026-2027','2026-09-06 03:42:02','2026-09-16 13:44:31',NULL,'DOT_1','HOC_KY_1','CUOI_KY','2026-2027'),
(4,'Thi Giữa kỳ HK1  2026-2027','2026-10-01','2026-10-31','NHAP','Kỳ thi giữa học kỳ 1 năm 2026-2027','2026-09-06 16:13:54','2026-09-16 13:44:31',NULL,'DOT_1','HOC_KY_1','GIUA_KY','2026-2027'),
(5,'Thi hè 2025-2026','2026-07-01','2026-07-15','DA_KET_THUC','Kỳ thi hè năm học 2025-2026','2026-09-16 17:01:35','2026-09-16 18:43:55',NULL,'DOT_HE','HOC_KY_HE','CUOI_KY','2025-2026');
/*!40000 ALTER TABLE `ky_thi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ky_thi_mon_thi`
--

DROP TABLE IF EXISTS `ky_thi_mon_thi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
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
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ky_thi_mon_thi`
--

LOCK TABLES `ky_thi_mon_thi` WRITE;
/*!40000 ALTER TABLE `ky_thi_mon_thi` DISABLE KEYS */;
INSERT INTO `ky_thi_mon_thi` VALUES
(6,4,6,'2026-10-15','2026-09-06 16:13:54'),
(7,4,7,'2026-10-16','2026-09-06 16:13:54'),
(9,1,1,'2025-12-15','2026-09-10 13:33:37'),
(10,1,2,'2025-12-17','2026-09-10 13:33:37'),
(11,1,3,'2025-12-19','2026-09-10 13:33:37'),
(12,1,4,'2025-12-22','2026-09-10 13:33:37'),
(13,1,5,'2025-12-24','2026-09-10 13:33:37'),
(14,5,1,'2026-07-02','2026-09-17 09:15:00'),
(15,5,2,'2026-07-05','2026-09-17 09:15:00'),
(16,5,5,'2026-07-08','2026-09-17 09:15:00');
/*!40000 ALTER TABLE `ky_thi_mon_thi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lich_su_import`
--

DROP TABLE IF EXISTS `lich_su_import`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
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
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lich_su_import`
--

LOCK TABLES `lich_su_import` WRITE;
/*!40000 ALTER TABLE `lich_su_import` DISABLE KEYS */;
/*!40000 ALTER TABLE `lich_su_import` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `lop`
--

DROP TABLE IF EXISTS `lop`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `lop` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `ten_lop` varchar(50) NOT NULL,
  `khoa_id` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKrie6swmkdv704spu9fxvdleju` (`khoa_id`),
  CONSTRAINT `FKrie6swmkdv704spu9fxvdleju` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=46 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `lop`
--

LOCK TABLES `lop` WRITE;
/*!40000 ALTER TABLE `lop` DISABLE KEYS */;
INSERT INTO `lop` VALUES
(31,'2026-09-17 18:37:07.000000','CNTT01',1),
(32,'2026-09-17 18:37:07.000000','CNTT02',1),
(33,'2026-09-17 18:37:07.000000','CNTT03',1),
(34,'2026-09-17 18:37:07.000000','DTVT01',2),
(35,'2026-09-17 18:37:07.000000','DTVT02',2),
(36,'2026-09-17 18:37:07.000000','KTE01',3),
(37,'2026-09-17 18:37:07.000000','KTE02',3),
(38,'2026-09-17 18:37:07.000000','NN01',4),
(39,'2026-09-17 18:37:07.000000','NN02',4);
/*!40000 ALTER TABLE `lop` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `mon_thi`
--

DROP TABLE IF EXISTS `mon_thi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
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
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `mon_thi`
--

LOCK TABLES `mon_thi` WRITE;
/*!40000 ALTER TABLE `mon_thi` DISABLE KEYS */;
INSERT INTO `mon_thi` VALUES
(1,'CSDL','Cơ sở dữ liệu',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(2,'LTJ','Lập trình Java',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(3,'GT','Giải tích',120,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(4,'KTVM','Kinh tế vi mô',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(5,'MMT','Mạng máy tính',90,'2026-09-06 03:42:02','2026-09-06 03:42:02'),
(6,'INT3110','Kiểm thử phần mềm',90,'2026-09-06 16:10:00','2026-09-06 16:10:00'),
(7,'INT3220','Trí tuệ nhân tạo',120,'2026-09-06 16:10:00','2026-09-06 16:10:00');
/*!40000 ALTER TABLE `mon_thi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nguoi_dung`
--

DROP TABLE IF EXISTS `nguoi_dung`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `nguoi_dung` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_nd` varchar(50) DEFAULT NULL COMMENT 'Mã SV / GV / Admin',
  `ho_ten` varchar(200) NOT NULL,
  `ngay_sinh` date DEFAULT NULL,
  `lop_id` bigint(20) DEFAULT NULL COMMENT 'FK chuẩn hoá song song với cột lop (chuỗi tự do) - xem 03_chuan_hoa_3nf.sql',
  `lop_nhap_tay` varchar(50) DEFAULT NULL COMMENT 'Xem comment cùng tên ở bảng thi_sinh',
  `email` varchar(150) NOT NULL,
  `mat_khau` varchar(255) NOT NULL COMMENT 'BCrypt hash',
  `vai_tro` enum('ADMIN','QUAN_LY','GIANG_VIEN','SINH_VIEN') NOT NULL DEFAULT 'SINH_VIEN',
  `kich_hoat` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `khoa_den_thoi_diem` datetime(6) DEFAULT NULL,
  `so_lan_dang_nhap_sai` int(11) NOT NULL DEFAULT 0,
  `chuc_vu_quan_ly` enum('TRUONG_KHOA','PHO_KHOA') DEFAULT NULL,
  `khoa_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `ma_nd` (`ma_nd`),
  KEY `fk_nd_khoa` (`khoa_id`),
  KEY `fk_nd_lop` (`lop_id`),
  CONSTRAINT `fk_nd_khoa` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`),
  CONSTRAINT `fk_nd_lop` FOREIGN KEY (`lop_id`) REFERENCES `lop` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=92 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nguoi_dung`
--

LOCK TABLES `nguoi_dung` WRITE;
/*!40000 ALTER TABLE `nguoi_dung` DISABLE KEYS */;
INSERT INTO `nguoi_dung` VALUES
(1,'AD01','Cán bộ Admin',NULL,NULL,NULL,'admin@eaut.edu.vn','$2a$10$WxHdxG1tWR0DjBwWfCNSM.NF9jNuHhyRMjNViLGqJfo7MGB2ceZOm','ADMIN',1,'2026-09-06 03:42:02','2026-09-13 16:47:50',NULL,0,NULL,NULL),
(2,'GV001','Nguyễn Văn Minh',NULL,NULL,NULL,'nguyenvanminh@eaut.edu.vn','$2a$10$AjC/UvkMD0676F/GD7xD6O6uwJv3kQxx5YWa8G4phao7lQUOK8ZPK','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(3,'GV002','Trần Thị Lan',NULL,NULL,NULL,'tranthilan@eaut.edu.vn','$2a$10$sKX4nXk2BiPy.TTLqigu5.06QEIf1EUrLrZfOOJLLvpONVnNFUrRG','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(4,'GV003','Lê Quốc Hùng',NULL,NULL,NULL,'lequochung@eaut.edu.vn','$2a$10$NsI0iqfKBlJXd4XHbcsMH.edTYP5dBUVd.zYhlU.KkN6T.KmxCfbm','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(5,'GV004','Phạm Thị Thu Hương',NULL,NULL,NULL,'phamthuhuong@eaut.edu.vn','$2a$10$yeA.St.gAzIZ5el8hS/2Oed548sjC2kBv21Ih3SujNS.VVg0cc20u','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(6,'GV005','Hoàng Đức Thắng',NULL,NULL,NULL,'hoangducthang@eaut.edu.vn','$2a$10$uKAQweTAVJhwQtmqliyYguRHaryEfVLN6pD/eTjTRqQRpgBIwckjO','GIANG_VIEN',1,'2026-09-06 03:42:02','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(76,'GV006','Vũ Thị Ngọc Anh',NULL,NULL,NULL,'vuthingocanh@eaut.edu.vn','$2a$10$WT5b/lmOCocJZdlPmALIoeMYud5rCkcVg.Iz9Xe0f.sma72v2nXXi','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(77,'GV007','Đặng Văn Hòa',NULL,NULL,NULL,'dangvanhoa@eaut.edu.vn','$2a$10$gJ6ixvLu8FLPqrHFPd3KieL/aSqgFrnDfaTm1qjCcHq64icmiEE5O','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(78,'GV008','Bùi Thị Kim Oanh',NULL,NULL,NULL,'buithikimoanh@eaut.edu.vn','$2a$10$v.SirMaqxf1lzBJXghT9Ru3zoKByQpft2DQXTsjyGbI2TfgJ2.vMa','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(79,'GV009','Đỗ Quang Huy',NULL,NULL,NULL,'doquanghuy@eaut.edu.vn','$2a$10$c9uttcdg.jilQxwYDiWaMOMQjm/Cd19ajW35NGxKv4t3CDIA.cRle','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:54',NULL,0,NULL,NULL),
(80,'GV010','Ngô Thị Bích Ngọc',NULL,NULL,NULL,'ngothibichngoc@eaut.edu.vn','$2a$10$/ADxTvbABdnFzPHhfs9QtOPZ179Jc3MKk6rfi/csSZA6Ftbdddl5a','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:55',NULL,0,NULL,NULL),
(81,'GV011','Dương Văn Phúc',NULL,NULL,NULL,'duongvanphuc@eaut.edu.vn','$2a$10$sOeTov5BI0n.0yeBFK3aQO7S2cvjgml7PfDuXboNZCfowiUjXBRyK','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:55',NULL,0,NULL,NULL),
(82,'GV012','Lý Thị Thu Trang',NULL,NULL,NULL,'lythithutrang@eaut.edu.vn','$2a$10$POa5u69wQIfBFG2X2De0UODFH2ppqbqHN1qqMBFPZBFPn4igVA03K','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:55',NULL,0,NULL,NULL),
(83,'GV013','Đinh Văn Sơn',NULL,NULL,NULL,'dinhvanson@eaut.edu.vn','$2a$10$FAGI0soVkMFD3xRTWPx.GeghOc0.jl.oWZQhUGgKdvUiGp6FauTMa','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:55',NULL,0,NULL,NULL),
(84,'GV014','Trương Thị Mai Linh',NULL,NULL,NULL,'truongthimailinh@eaut.edu.vn','$2a$10$GUmnpGzDpGA7dV7P7f.1zeRGsHjsvFJuLOuMD99o1ntfkwa9KbUhu','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:55',NULL,0,NULL,NULL),
(85,'GV015','Đoàn Văn Khánh',NULL,NULL,NULL,'doanvankhanh@eaut.edu.vn','$2a$10$aP8146DvpVT5DdU246ltae/W1j4.V4M0uWPEmUDhRuNt20aSe96tq','GIANG_VIEN',1,'2026-09-10 13:33:37','2026-09-17 18:17:55',NULL,0,NULL,NULL),
(86,'QL001','Trưởng khoa CNTT',NULL,NULL,NULL,'truongkhoa.cntt@eaut.edu.vn','$2a$10$Vx1xG/.ZVwuaIrLh1Jz.xO97.0AMqcxoHt6L8SbLjnHVxtYAQ0ZqW','QUAN_LY',1,'2026-09-16 13:44:31','2026-09-16 16:40:25',NULL,0,'TRUONG_KHOA',1),
(87,'QL002','Phó khoa CNTT',NULL,NULL,NULL,'phokhoa.cntt@eaut.edu.vn','$2a$10$Iz8ZN9BO4CTr6k.52jx6h.i633T2KAhdEn2eG9sWCWCXBdTYskAdC','QUAN_LY',1,'2026-09-16 13:44:31','2026-09-16 16:39:37',NULL,0,'PHO_KHOA',1);
/*!40000 ALTER TABLE `nguoi_dung` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `nhat_ky_he_thong`
--

DROP TABLE IF EXISTS `nhat_ky_he_thong`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `nhat_ky_he_thong` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `loai_nhat_ky` enum('DANG_NHAP','HANH_VI_GIANG_VIEN','HANH_VI_ADMIN','HANH_VI_QUAN_LY','TRUY_CAP_TRAI_PHEP') NOT NULL,
  `tai_khoan` varchar(150) DEFAULT NULL COMMENT 'Email tài khoản thực hiện hành động',
  `ho_ten` varchar(200) DEFAULT NULL,
  `vai_tro` varchar(30) DEFAULT NULL,
  `hanh_dong` varchar(255) NOT NULL COMMENT 'Tên hành động ngắn gọn, vd: Tạo kỳ thi',
  `mo_ta` text DEFAULT NULL COMMENT 'Chi tiết tham số/nội dung hành động',
  `ket_qua` enum('THANH_CONG','THAT_BAI') DEFAULT NULL,
  `ghi_chu_loi` text DEFAULT NULL,
  `dia_chi_ip` varchar(64) DEFAULT NULL,
  `thoi_gian` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_nkht_loai` (`loai_nhat_ky`),
  KEY `idx_nkht_thoi_gian` (`thoi_gian`),
  KEY `idx_nkht_tai_khoan` (`tai_khoan`)
) ENGINE=InnoDB AUTO_INCREMENT=88 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `nhat_ky_he_thong`
--

LOCK TABLES `nhat_ky_he_thong` WRITE;
/*!40000 ALTER TABLE `nhat_ky_he_thong` DISABLE KEYS */;
INSERT INTO `nhat_ky_he_thong` VALUES
(1,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 13:02:07'),
(2,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Thêm thí sinh thủ công nhiều môn','dto=com.truong.quanlykythi.dto.ThiSinhManualAddDTO@26621ccf','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 13:03:50'),
(3,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Xóa thí sinh','id=275, caThiId=12','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 13:04:28'),
(4,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 13:19:56'),
(5,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:00:01'),
(6,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:02:17'),
(7,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:04:39'),
(8,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:10:04'),
(9,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:14:28'),
(10,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng nhập thành công','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:18:40'),
(11,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng xuất','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:18:56'),
(12,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thất bại','Tài khoản: admin@eaut.edu.vn','THAT_BAI','Bad credentials','0:0:0:0:0:0:0:1','2026-09-13 16:47:38'),
(13,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thất bại','Tài khoản: admin@eaut.edu.vn','THAT_BAI','Bad credentials','0:0:0:0:0:0:0:1','2026-09-13 16:47:44'),
(14,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:47:50'),
(15,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Xóa môn thi khỏi kỳ thi','kyThiId=2, ktmtId=3','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:55:06'),
(16,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Xóa môn thi khỏi kỳ thi','kyThiId=2, ktmtId=4','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:55:09'),
(17,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Xóa môn thi khỏi kỳ thi','kyThiId=2, ktmtId=5','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 16:55:11'),
(18,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 17:13:23'),
(19,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 17:20:54'),
(20,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-13 17:27:38'),
(21,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 14:55:52'),
(22,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 15:55:53'),
(23,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng xuất','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 17:41:18'),
(24,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng nhập thành công','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 17:41:24'),
(25,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 17:47:31'),
(26,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 18:19:02'),
(27,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng xuất','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 18:36:51'),
(28,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng nhập thành công','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 18:36:54'),
(29,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng xuất','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 18:43:38'),
(30,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-14 18:43:41'),
(31,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 13:40:44'),
(32,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng xuất','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 13:41:49'),
(33,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng nhập thành công','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 13:41:53'),
(34,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng xuất','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 13:42:07'),
(35,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT (mẫu)','QUAN_LY','Đăng nhập thất bại','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THAT_BAI','Bad credentials','0:0:0:0:0:0:0:1','2026-09-16 16:25:10'),
(36,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT (mẫu)','QUAN_LY','Đăng nhập thất bại','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THAT_BAI','Bad credentials','0:0:0:0:0:0:0:1','2026-09-16 16:25:20'),
(37,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:31:24'),
(38,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Tạo tài khoản Quản lý','dto=QuanLyTaiKhoanDTO(id=null, hoTen=Trưởng khoa CNTT, email=admin@eaut.edu.vn, matKhau=123456, chucVuQuanLy=TRUONG_KHOA, khoaId=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:32:06'),
(39,'TRUY_CAP_TRAI_PHEP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Truy cập trái phép (403)','Cố truy cập trái phép: GET /quan-ly/giang-vien (IP: 0:0:0:0:0:0:0:1)','THAT_BAI','Access Denied','0:0:0:0:0:0:0:1','2026-09-16 16:33:03'),
(40,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Cập nhật tài khoản Quản lý','id=86, dto=QuanLyTaiKhoanDTO(id=86, hoTen=Trưởng khoa CNTT, email=truongkhoa.cntt@eaut.edu.vn, matKhau=123456, chucVuQuanLy=TRUONG_KHOA, khoaId=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:38:44'),
(41,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Cập nhật tài khoản Quản lý','id=86, dto=QuanLyTaiKhoanDTO(id=86, hoTen=Trưởng khoa CNTT, email=truongkhoa.cntt@eaut.edu.vn, matKhau=12345678@, chucVuQuanLy=TRUONG_KHOA, khoaId=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:39:03'),
(42,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Cập nhật tài khoản Quản lý','id=86, dto=QuanLyTaiKhoanDTO(id=86, hoTen=Trưởng khoa CNTT (mẫu), email=truongkhoa.cntt@eaut.edu.vn, matKhau=Leanhtuan147@, chucVuQuanLy=TRUONG_KHOA, khoaId=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:39:20'),
(43,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Cập nhật tài khoản Quản lý','id=86, dto=QuanLyTaiKhoanDTO(id=86, hoTen=Trưởng khoa CNTT, email=truongkhoa.cntt@eaut.edu.vn, matKhau=null, chucVuQuanLy=TRUONG_KHOA, khoaId=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:39:26'),
(44,'HANH_VI_ADMIN','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Cập nhật tài khoản Quản lý','id=87, dto=QuanLyTaiKhoanDTO(id=87, hoTen=Phó khoa CNTT, email=phokhoa.cntt@eaut.edu.vn, matKhau=Leanhtuan147@, chucVuQuanLy=PHO_KHOA, khoaId=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:39:37'),
(45,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng xuất','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:39:59'),
(46,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thất bại','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THAT_BAI','Bad credentials','0:0:0:0:0:0:0:1','2026-09-16 16:40:13'),
(47,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:40:25'),
(48,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Tạo khóa học','dto=KhoaHocDTO(id=null, tenKhoaHoc=1, namBatDau=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:42:43'),
(49,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Xóa khóa học','id=7','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:42:54'),
(50,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Tạo khoa','dto=KhoaDTO(id=null, maKhoa=1, tenKhoa=1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:43:05'),
(51,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Xóa khoa','id=13','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:43:09'),
(52,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Tạo/Cập nhật kỳ thi','kyThiDTO=KyThiDTO(id=null, tenKyThi=Thi giữa kỳ HK2 2025-2026, ngayBatDau=2025-07-02, ngayKetThuc=2025-07-10, moTa=null, trangThai=NHAP, namHoc=2025, hocKy=HOC_KY_HE, loaiKyThi=GIUA_KY, dot=DOT_1)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:46:25'),
(53,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Cập nhật khóa học','id=1, dto=KhoaHocDTO(id=1, tenKhoaHoc=K181, namBatDau=2021)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:51:34'),
(54,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Cập nhật khóa học','id=1, dto=KhoaHocDTO(id=1, tenKhoaHoc=K18, namBatDau=2021)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 16:51:40'),
(55,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng xuất','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:03:02'),
(56,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:03:03'),
(57,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:03:07'),
(58,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:04:23'),
(59,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:07:31'),
(60,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:08:53'),
(61,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:09:08'),
(62,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng xuất','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:09:11'),
(63,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng nhập thành công','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:09:14'),
(64,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng xuất','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:09:17'),
(65,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:09:20'),
(66,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng nhập thành công','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:16:17'),
(67,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng xuất','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:16:20'),
(68,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:16:26'),
(69,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:16:30'),
(70,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:16:38'),
(71,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng nhập thành công','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:49:03'),
(72,'DANG_NHAP','nguyenvanminh@eaut.edu.vn','Nguyễn Văn Minh','GIANG_VIEN','Đăng xuất','Tài khoản: nguyenvanminh@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:49:05'),
(73,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:49:11'),
(74,'DANG_NHAP','phokhoa.cntt@eaut.edu.vn','Phó khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: phokhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 17:49:22'),
(75,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 19:55:20'),
(76,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng xuất','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 19:55:34'),
(77,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 19:55:35'),
(78,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Cập nhật khoa','id=4, dto=KhoaDTO(id=4, maKhoa=NN1, tenKhoa=Ngoại ngữ)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 19:56:22'),
(79,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Cập nhật khoa','id=4, dto=KhoaDTO(id=4, maKhoa=NN, tenKhoa=Ngoại ngữ)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 19:56:29'),
(80,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-16 20:09:33'),
(81,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-17 18:06:54'),
(82,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Cập nhật giảng viên','id=3, dto=GiangVienDTO(id=3, maGv=GV003, hoTen=Lê Quốc Hùng, khoaId=2, monGiangDayChinh=Giải tích, email=lequochung1@eaut.edu.vn, matKhau=null, nguoiDungId=4)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-17 18:12:19'),
(83,'HANH_VI_QUAN_LY','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Cập nhật giảng viên','id=3, dto=GiangVienDTO(id=3, maGv=GV003, hoTen=Lê Quốc Hùng, khoaId=2, monGiangDayChinh=Giải tích, email=lequochung@eaut.edu.vn, matKhau=null, nguoiDungId=4)','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-17 18:12:31'),
(84,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng xuất','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-17 18:12:34'),
(85,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng nhập thành công','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-17 18:12:36'),
(86,'DANG_NHAP','admin@eaut.edu.vn','Cán bộ Admin','ADMIN','Đăng xuất','Tài khoản: admin@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-17 18:13:04'),
(87,'DANG_NHAP','truongkhoa.cntt@eaut.edu.vn','Trưởng khoa CNTT','QUAN_LY','Đăng nhập thành công','Tài khoản: truongkhoa.cntt@eaut.edu.vn','THANH_CONG',NULL,'0:0:0:0:0:0:0:1','2026-09-17 18:18:30');
/*!40000 ALTER TABLE `nhat_ky_he_thong` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `phan_cong_coi_thi`
--

DROP TABLE IF EXISTS `phan_cong_coi_thi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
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
) ENGINE=InnoDB AUTO_INCREMENT=56 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `phan_cong_coi_thi`
--

LOCK TABLES `phan_cong_coi_thi` WRITE;
/*!40000 ALTER TABLE `phan_cong_coi_thi` DISABLE KEYS */;
INSERT INTO `phan_cong_coi_thi` VALUES
(7,1,3,1,'GIAM_THI_1','2026-09-08 10:46:26',NULL,'CHUA_XAC_NHAN'),
(8,2,7,1,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(9,3,7,1,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(10,4,7,2,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(11,5,7,2,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(12,13,8,4,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(13,15,8,4,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(14,16,8,5,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(15,17,8,5,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(16,18,9,7,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(17,19,9,7,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(18,21,9,8,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(19,22,9,8,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(20,1,10,9,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(21,2,10,9,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(22,3,10,10,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(23,5,10,10,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(24,13,11,11,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(25,14,11,11,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(26,15,11,6,'GIAM_THI_1','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(27,16,11,6,'GIAM_THI_2','2026-09-10 13:33:38',NULL,'DA_HOAN_THANH'),
(39,2,3,1,'GIAM_THI_2','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(40,3,3,2,'GIAM_THI_1','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(41,4,3,2,'GIAM_THI_2','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(42,5,4,4,'GIAM_THI_1','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(43,13,4,4,'GIAM_THI_2','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(44,14,4,5,'GIAM_THI_1','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(45,15,4,5,'GIAM_THI_2','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(46,16,12,9,'GIAM_THI_1','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(47,17,12,9,'GIAM_THI_2','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(48,18,12,10,'GIAM_THI_1','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(49,19,12,10,'GIAM_THI_2','2026-09-11 15:07:16',NULL,'CHUA_XAC_NHAN'),
(50,1,13,3,'GIAM_THI_1','2026-09-17 09:15:00',NULL,'DA_HOAN_THANH'),
(51,2,13,3,'GIAM_THI_2','2026-09-17 09:15:00',NULL,'DA_HOAN_THANH'),
(52,3,14,6,'GIAM_THI_1','2026-09-17 09:15:00',NULL,'DA_HOAN_THANH'),
(53,4,14,6,'GIAM_THI_2','2026-09-17 09:15:00',NULL,'DA_HOAN_THANH'),
(54,5,15,7,'GIAM_THI_1','2026-09-17 09:15:00',NULL,'DA_HOAN_THANH'),
(55,13,15,7,'GIAM_THI_2','2026-09-17 09:15:00',NULL,'DA_HOAN_THANH');
/*!40000 ALTER TABLE `phan_cong_coi_thi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `phong_thi`
--

DROP TABLE IF EXISTS `phong_thi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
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
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `phong_thi`
--

LOCK TABLES `phong_thi` WRITE;
/*!40000 ALTER TABLE `phong_thi` DISABLE KEYS */;
INSERT INTO `phong_thi` VALUES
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
/*!40000 ALTER TABLE `phong_thi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `thi_sinh`
--

DROP TABLE IF EXISTS `thi_sinh`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `thi_sinh` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ma_sv` varchar(20) NOT NULL,
  `ho_ten` varchar(200) NOT NULL,
  `ngay_sinh` date DEFAULT NULL,
  `lop_id` bigint(20) DEFAULT NULL COMMENT 'FK chuẩn hoá song song với cột lop (chuỗi tự do) - xem 03_chuan_hoa_3nf.sql',
  `lop_nhap_tay` varchar(50) DEFAULT NULL COMMENT 'Chỉ có giá trị khi lop_id không resolve được (chưa rõ Khoa / tên lớp không khớp danh mục) - giữ nguyên chuỗi đã nhập để không mất dữ liệu; không vi phạm 3NF vì luôn NULL khi lop_id đã có giá trị (không trùng lặp dữ liệu)',
  `sbd` varchar(20) DEFAULT NULL COMMENT 'Số báo danh',
  `so_thu_tu_phong` int(11) DEFAULT NULL COMMENT 'Số thứ tự trong phòng',
  `ca_thi_id` bigint(20) NOT NULL,
  `phong_thi_id` bigint(20) DEFAULT NULL,
  `trang_thai` enum('BINH_THUONG','CAM_THI') NOT NULL DEFAULT 'BINH_THUONG',
  `ly_do_cam_thi` varchar(255) DEFAULT NULL,
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `khoa_id` bigint(20) DEFAULT NULL,
  `khoa_hoc_id` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_masv_cathi` (`ma_sv`,`ca_thi_id`),
  KEY `fk_ts_phongthi` (`phong_thi_id`),
  KEY `idx_thi_sinh_ca_thi` (`ca_thi_id`),
  KEY `fk_ts_khoa` (`khoa_id`),
  KEY `fk_ts_khoahoc` (`khoa_hoc_id`),
  KEY `fk_ts_lop` (`lop_id`),
  CONSTRAINT `FKhu85up1u2h854oq72q66vd7ah` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`),
  CONSTRAINT `FKnf11yki4oknshdvr7dptbdp3q` FOREIGN KEY (`khoa_hoc_id`) REFERENCES `khoa_hoc` (`id`),
  CONSTRAINT `fk_ts_cathi` FOREIGN KEY (`ca_thi_id`) REFERENCES `ca_thi` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ts_khoa` FOREIGN KEY (`khoa_id`) REFERENCES `khoa` (`id`),
  CONSTRAINT `fk_ts_khoahoc` FOREIGN KEY (`khoa_hoc_id`) REFERENCES `khoa_hoc` (`id`),
  CONSTRAINT `fk_ts_lop` FOREIGN KEY (`lop_id`) REFERENCES `lop` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_ts_phongthi` FOREIGN KEY (`phong_thi_id`) REFERENCES `phong_thi` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=325 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `thi_sinh`
--

LOCK TABLES `thi_sinh` WRITE;
/*!40000 ALTER TABLE `thi_sinh` DISABLE KEYS */;
INSERT INTO `thi_sinh` VALUES
(6,'SV001','Nguyễn Văn An','2004-01-01',35,NULL,'SV001-CSDL',1,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(7,'SV003','Lê Hữu Cường','2004-01-01',39,NULL,'SV003-CSDL',2,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(8,'SV005','Hoàng Minh Đạt','2004-01-01',35,NULL,'SV005-CSDL',3,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(9,'SV006','Huỳnh Thị Giang','2004-01-01',36,NULL,'SV006-CSDL',4,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(10,'SV009','Võ Anh Hùng','2004-01-01',35,NULL,'SV009-CSDL',5,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(11,'SV010','Đặng Thị Hương','2004-01-01',36,NULL,'SV010-CSDL',6,7,1,'CAM_THI','Đi muộn quá 15 phút so với giờ bắt đầu ca thi','2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(12,'SV011','Bùi Công Khang','2004-01-01',39,NULL,'SV011-CSDL',7,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(13,'SV014','Ngô Thị Linh','2004-01-01',36,NULL,'SV014-CSDL',8,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(14,'SV015','Dương Tiến Minh','2004-01-01',39,NULL,'SV015-CSDL',9,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(15,'SV016','Lý Thị My','2004-01-01',32,NULL,'SV016-CSDL',10,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(16,'SV018','Trương Ngọc Nga','2004-01-01',36,NULL,'SV018-CSDL',11,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(17,'SV020','Mai Thị Nhi','2004-01-01',33,NULL,'SV020-CSDL',12,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(18,'SV021','Nguyễn Đức Oanh','2004-01-01',35,NULL,'SV021-CSDL',13,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(19,'SV024','Phạm Văn Quân','2004-01-01',31,NULL,'SV024-CSDL',14,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(20,'SV025','Hoàng Thị Quỳnh','2004-01-01',35,NULL,'SV025-CSDL',15,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(21,'SV026','Huỳnh Công Sơn','2004-05-15',36,NULL,'SV026-CSDL',16,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(22,'SV029','Võ Thị Thanh','2004-05-15',35,NULL,'SV029-CSDL',17,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(23,'SV030','Đặng Minh Thắng','2004-05-15',36,NULL,'SV030-CSDL',18,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(24,'SV031','Bùi Thị Trang','2004-05-15',39,NULL,'SV031-CSDL',19,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(25,'SV033','Hồ Văn Tuấn','2004-05-15',35,NULL,'SV033-CSDL',20,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(26,'SV035','Dương Hữu Vinh','2004-05-15',39,NULL,'SV035-CSDL',21,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(27,'SV036','Lý Thị Yến','2004-05-15',31,NULL,'SV036-CSDL',22,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(28,'SV039','Đoàn Văn Đông','2004-05-15',39,NULL,'SV039-CSDL',23,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(29,'SV040','Mai Ngọc Duyên','2004-05-15',32,NULL,'SV040-CSDL',24,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(30,'SV041','Nguyễn Hữu Khoa','2004-05-15',35,NULL,'SV041-CSDL',25,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(31,'SV044','Phạm Thị Loan','2004-05-15',33,NULL,'SV044-CSDL',26,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(32,'SV045','Hoàng Văn Lộc','2004-05-15',35,NULL,'SV045-CSDL',27,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(33,'SV046','Huỳnh Thị Mến','2004-05-15',36,NULL,'SV046-CSDL',28,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(34,'SV048','Vũ Thị Nguyệt','2004-05-15',31,NULL,'SV048-CSDL',29,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(35,'SV050','Đặng Thị Thu','2004-05-15',36,NULL,'SV050-CSDL',30,7,1,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(36,'SV001','Nguyễn Văn An','2004-01-01',35,NULL,'SV001-LTJ',1,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(37,'SV002','Trần Thị Bình','2004-01-01',36,NULL,'SV002-LTJ',2,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(38,'SV005','Hoàng Minh Đạt','2004-01-01',35,NULL,'SV005-LTJ',3,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(39,'SV006','Huỳnh Thị Giang','2004-01-01',36,NULL,'SV006-LTJ',4,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(40,'SV007','Phan Quốc Hải','2004-01-01',39,NULL,'SV007-LTJ',5,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(41,'SV009','Võ Anh Hùng','2004-01-01',35,NULL,'SV009-LTJ',6,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(42,'SV011','Bùi Công Khang','2004-01-01',39,NULL,'SV011-LTJ',7,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(43,'SV012','Đỗ Thanh Lan','2004-01-01',31,NULL,'SV012-LTJ',8,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(44,'SV015','Dương Tiến Minh','2004-01-01',39,NULL,'SV015-LTJ',9,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(45,'SV016','Lý Thị My','2004-01-01',32,NULL,'SV016-LTJ',10,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(46,'SV017','Đinh Văn Nam','2004-01-01',35,NULL,'SV017-LTJ',11,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(47,'SV020','Mai Thị Nhi','2004-01-01',33,NULL,'SV020-LTJ',12,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(48,'SV021','Nguyễn Đức Oanh','2004-01-01',35,NULL,'SV021-LTJ',13,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(49,'SV022','Trần Quốc Phong','2004-01-01',36,NULL,'SV022-LTJ',14,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(50,'SV024','Phạm Văn Quân','2004-01-01',31,NULL,'SV024-LTJ',15,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(51,'SV026','Huỳnh Công Sơn','2004-05-15',36,NULL,'SV026-LTJ',16,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(52,'SV027','Phan Thị Thảo','2004-05-15',39,NULL,'SV027-LTJ',17,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(53,'SV030','Đặng Minh Thắng','2004-05-15',36,NULL,'SV030-LTJ',18,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(54,'SV031','Bùi Thị Trang','2004-05-15',39,NULL,'SV031-LTJ',19,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(55,'SV032','Đỗ Anh Trung','2004-05-15',33,NULL,'SV032-LTJ',20,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(56,'SV035','Dương Hữu Vinh','2004-05-15',39,NULL,'SV035-LTJ',21,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(57,'SV036','Lý Thị Yến','2004-05-15',31,NULL,'SV036-LTJ',22,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(58,'SV037','Đinh Quốc Bảo','2004-05-15',35,NULL,'SV037-LTJ',23,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(59,'SV039','Đoàn Văn Đông','2004-05-15',39,NULL,'SV039-LTJ',24,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(60,'SV041','Nguyễn Hữu Khoa','2004-05-15',35,NULL,'SV041-LTJ',25,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(61,'SV042','Trần Thị Kiều','2004-05-15',36,NULL,'SV042-LTJ',26,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(62,'SV045','Hoàng Văn Lộc','2004-05-15',35,NULL,'SV045-LTJ',27,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(63,'SV046','Huỳnh Thị Mến','2004-05-15',36,NULL,'SV046-LTJ',28,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(64,'SV047','Phan Đức Nghĩa','2004-05-15',39,NULL,'SV047-LTJ',29,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(65,'SV050','Đặng Thị Thu','2004-05-15',36,NULL,'SV050-LTJ',30,8,4,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(66,'SV002','Trần Thị Bình','2004-01-01',36,NULL,'SV002-GT',1,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(67,'SV003','Lê Hữu Cường','2004-01-01',39,NULL,'SV003-GT',2,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(68,'SV006','Huỳnh Thị Giang','2004-01-01',36,NULL,'SV006-GT',3,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(69,'SV007','Phan Quốc Hải','2004-01-01',39,NULL,'SV007-GT',4,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(70,'SV008','Vũ Thu Hà','2004-01-01',33,NULL,'SV008-GT',5,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(71,'SV011','Bùi Công Khang','2004-01-01',39,NULL,'SV011-GT',6,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(72,'SV012','Đỗ Thanh Lan','2004-01-01',31,NULL,'SV012-GT',7,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(73,'SV013','Hồ Xuân Long','2004-01-01',35,NULL,'SV013-GT',8,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(74,'SV015','Dương Tiến Minh','2004-01-01',39,NULL,'SV015-GT',9,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(75,'SV017','Đinh Văn Nam','2004-01-01',35,NULL,'SV017-GT',10,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(76,'SV018','Trương Ngọc Nga','2004-01-01',36,NULL,'SV018-GT',11,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(77,'SV021','Nguyễn Đức Oanh','2004-01-01',35,NULL,'SV021-GT',12,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(78,'SV022','Trần Quốc Phong','2004-01-01',36,NULL,'SV022-GT',13,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(79,'SV023','Lê Thị Phương','2004-01-01',39,NULL,'SV023-GT',14,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(80,'SV026','Huỳnh Công Sơn','2004-05-15',36,NULL,'SV026-GT',15,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(81,'SV027','Phan Thị Thảo','2004-05-15',39,NULL,'SV027-GT',16,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(82,'SV028','Vũ Đăng Tài','2004-05-15',32,NULL,'SV028-GT',17,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(83,'SV030','Đặng Minh Thắng','2004-05-15',36,NULL,'SV030-GT',18,9,7,'CAM_THI','Sử dụng tài liệu trái phép trong phòng thi','2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(84,'SV032','Đỗ Anh Trung','2004-05-15',33,NULL,'SV032-GT',19,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(85,'SV033','Hồ Văn Tuấn','2004-05-15',35,NULL,'SV033-GT',20,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(86,'SV036','Lý Thị Yến','2004-05-15',31,NULL,'SV036-GT',21,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(87,'SV037','Đinh Quốc Bảo','2004-05-15',35,NULL,'SV037-GT',22,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(88,'SV038','Trương Thị Châu','2004-05-15',36,NULL,'SV038-GT',23,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(89,'SV041','Nguyễn Hữu Khoa','2004-05-15',35,NULL,'SV041-GT',24,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(90,'SV042','Trần Thị Kiều','2004-05-15',36,NULL,'SV042-GT',25,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(91,'SV043','Lê Công Lâm','2004-05-15',39,NULL,'SV043-GT',26,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(92,'SV045','Hoàng Văn Lộc','2004-05-15',35,NULL,'SV045-GT',27,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(93,'SV047','Phan Đức Nghĩa','2004-05-15',39,NULL,'SV047-GT',28,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(94,'SV048','Vũ Thị Nguyệt','2004-05-15',31,NULL,'SV048-GT',29,9,7,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(95,'SV002','Trần Thị Bình','2004-01-01',36,NULL,'SV002-KTVM',1,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(96,'SV003','Lê Hữu Cường','2004-01-01',39,NULL,'SV003-KTVM',2,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(97,'SV004','Phạm Ngọc Dung','2004-01-01',32,NULL,'SV004-KTVM',3,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(98,'SV006','Huỳnh Thị Giang','2004-01-01',36,NULL,'SV006-KTVM',4,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(99,'SV008','Vũ Thu Hà','2004-01-01',33,NULL,'SV008-KTVM',5,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(100,'SV009','Võ Anh Hùng','2004-01-01',35,NULL,'SV009-KTVM',6,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(101,'SV012','Đỗ Thanh Lan','2004-01-01',31,NULL,'SV012-KTVM',7,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(102,'SV013','Hồ Xuân Long','2004-01-01',35,NULL,'SV013-KTVM',8,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(103,'SV014','Ngô Thị Linh','2004-01-01',36,NULL,'SV014-KTVM',9,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(104,'SV017','Đinh Văn Nam','2004-01-01',35,NULL,'SV017-KTVM',10,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(105,'SV018','Trương Ngọc Nga','2004-01-01',36,NULL,'SV018-KTVM',11,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(106,'SV019','Đoàn Hữu Nhân','2004-01-01',39,NULL,'SV019-KTVM',12,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(107,'SV021','Nguyễn Đức Oanh','2004-01-01',35,NULL,'SV021-KTVM',13,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(108,'SV023','Lê Thị Phương','2004-01-01',39,NULL,'SV023-KTVM',14,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(109,'SV024','Phạm Văn Quân','2004-01-01',31,NULL,'SV024-KTVM',15,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(110,'SV027','Phan Thị Thảo','2004-05-15',39,NULL,'SV027-KTVM',16,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(111,'SV028','Vũ Đăng Tài','2004-05-15',32,NULL,'SV028-KTVM',17,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(112,'SV029','Võ Thị Thanh','2004-05-15',35,NULL,'SV029-KTVM',18,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(113,'SV032','Đỗ Anh Trung','2004-05-15',33,NULL,'SV032-KTVM',19,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(114,'SV033','Hồ Văn Tuấn','2004-05-15',35,NULL,'SV033-KTVM',20,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(115,'SV034','Ngô Thị Vân','2004-05-15',36,NULL,'SV034-KTVM',21,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(116,'SV036','Lý Thị Yến','2004-05-15',31,NULL,'SV036-KTVM',22,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(117,'SV038','Trương Thị Châu','2004-05-15',36,NULL,'SV038-KTVM',23,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(118,'SV039','Đoàn Văn Đông','2004-05-15',39,NULL,'SV039-KTVM',24,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(119,'SV042','Trần Thị Kiều','2004-05-15',36,NULL,'SV042-KTVM',25,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(120,'SV043','Lê Công Lâm','2004-05-15',39,NULL,'SV043-KTVM',26,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(121,'SV044','Phạm Thị Loan','2004-05-15',33,NULL,'SV044-KTVM',27,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(122,'SV047','Phan Đức Nghĩa','2004-05-15',39,NULL,'SV047-KTVM',28,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(123,'SV048','Vũ Thị Nguyệt','2004-05-15',31,NULL,'SV048-KTVM',29,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(124,'SV049','Võ Văn Phúc','2004-05-15',35,NULL,'SV049-KTVM',30,10,9,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(125,'SV003','Lê Hữu Cường','2004-01-01',39,NULL,'SV003-MMT',1,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(126,'SV004','Phạm Ngọc Dung','2004-01-01',32,NULL,'SV004-MMT',2,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(127,'SV005','Hoàng Minh Đạt','2004-01-01',35,NULL,'SV005-MMT',3,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(128,'SV008','Vũ Thu Hà','2004-01-01',33,NULL,'SV008-MMT',4,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(129,'SV009','Võ Anh Hùng','2004-01-01',35,NULL,'SV009-MMT',5,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(130,'SV010','Đặng Thị Hương','2004-01-01',36,NULL,'SV010-MMT',6,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(131,'SV012','Đỗ Thanh Lan','2004-01-01',31,NULL,'SV012-MMT',7,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(132,'SV014','Ngô Thị Linh','2004-01-01',36,NULL,'SV014-MMT',8,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(133,'SV015','Dương Tiến Minh','2004-01-01',39,NULL,'SV015-MMT',9,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(134,'SV018','Trương Ngọc Nga','2004-01-01',36,NULL,'SV018-MMT',10,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,1),
(135,'SV019','Đoàn Hữu Nhân','2004-01-01',39,NULL,'SV019-MMT',11,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(136,'SV020','Mai Thị Nhi','2004-01-01',33,NULL,'SV020-MMT',12,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(137,'SV023','Lê Thị Phương','2004-01-01',39,NULL,'SV023-MMT',13,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,1),
(138,'SV024','Phạm Văn Quân','2004-01-01',31,NULL,'SV024-MMT',14,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,1),
(139,'SV025','Hoàng Thị Quỳnh','2004-01-01',35,NULL,'SV025-MMT',15,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,1),
(140,'SV027','Phan Thị Thảo','2004-05-15',39,NULL,'SV027-MMT',16,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(141,'SV029','Võ Thị Thanh','2004-05-15',35,NULL,'SV029-MMT',17,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(142,'SV030','Đặng Minh Thắng','2004-05-15',36,NULL,'SV030-MMT',18,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(143,'SV033','Hồ Văn Tuấn','2004-05-15',35,NULL,'SV033-MMT',19,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(144,'SV034','Ngô Thị Vân','2004-05-15',36,NULL,'SV034-MMT',20,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(145,'SV035','Dương Hữu Vinh','2004-05-15',39,NULL,'SV035-MMT',21,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(146,'SV038','Trương Thị Châu','2004-05-15',36,NULL,'SV038-MMT',22,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(147,'SV039','Đoàn Văn Đông','2004-05-15',39,NULL,'SV039-MMT',23,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',4,2),
(148,'SV040','Mai Ngọc Duyên','2004-05-15',32,NULL,'SV040-MMT',24,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(149,'SV042','Trần Thị Kiều','2004-05-15',36,NULL,'SV042-MMT',25,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(150,'SV044','Phạm Thị Loan','2004-05-15',33,NULL,'SV044-MMT',26,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(151,'SV045','Hoàng Văn Lộc','2004-05-15',35,NULL,'SV045-MMT',27,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(152,'SV048','Vũ Thị Nguyệt','2004-05-15',31,NULL,'SV048-MMT',28,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',1,2),
(153,'SV049','Võ Văn Phúc','2004-05-15',35,NULL,'SV049-MMT',29,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',2,2),
(154,'SV050','Đặng Thị Thu','2004-05-15',36,NULL,'SV050-MMT',30,11,11,'BINH_THUONG',NULL,'2026-09-10 13:33:38','2026-09-19 11:00:23',3,2),
(215,'SV001','Nguyễn Văn An','2004-01-01',35,NULL,'SV001-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(216,'SV002','Trần Thị Bình','2004-01-01',36,NULL,'SV002-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(217,'SV003','Lê Hữu Cường','2004-01-01',39,NULL,'SV003-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(218,'SV004','Phạm Ngọc Dung','2004-01-01',32,NULL,'SV004-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(219,'SV005','Hoàng Minh Đạt','2004-01-01',35,NULL,'SV005-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(220,'SV006','Huỳnh Thị Giang','2004-01-01',36,NULL,'SV006-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(221,'SV007','Phan Quốc Hải','2004-01-01',39,NULL,'SV007-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(222,'SV008','Vũ Thu Hà','2004-01-01',33,NULL,'SV008-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(223,'SV009','Võ Anh Hùng','2004-01-01',35,NULL,'SV009-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(224,'SV010','Đặng Thị Hương','2004-01-01',36,NULL,'SV010-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(225,'SV011','Bùi Công Khang','2004-01-01',39,NULL,'SV011-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(226,'SV012','Đỗ Thanh Lan','2004-01-01',31,NULL,'SV012-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(227,'SV013','Hồ Xuân Long','2004-01-01',35,NULL,'SV013-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(228,'SV014','Ngô Thị Linh','2004-01-01',36,NULL,'SV014-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(229,'SV015','Dương Tiến Minh','2004-01-01',39,NULL,'SV015-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(230,'SV016','Lý Thị My','2004-01-01',32,NULL,'SV016-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(231,'SV017','Đinh Văn Nam','2004-01-01',35,NULL,'SV017-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(232,'SV018','Trương Ngọc Nga','2004-01-01',36,NULL,'SV018-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(233,'SV019','Đoàn Hữu Nhân','2004-01-01',39,NULL,'SV019-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(234,'SV020','Mai Thị Nhi','2004-01-01',33,NULL,'SV020-INT3110',NULL,3,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(235,'SV021','Nguyễn Đức Oanh','2004-01-01',35,NULL,'SV021-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(236,'SV022','Trần Quốc Phong','2004-01-01',36,NULL,'SV022-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(237,'SV023','Lê Thị Phương','2004-01-01',39,NULL,'SV023-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(238,'SV024','Phạm Văn Quân','2004-01-01',31,NULL,'SV024-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(239,'SV025','Hoàng Thị Quỳnh','2004-01-01',35,NULL,'SV025-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(240,'SV026','Huỳnh Công Sơn','2004-05-15',36,NULL,'SV026-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,2),
(241,'SV027','Phan Thị Thảo','2004-05-15',39,NULL,'SV027-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,2),
(242,'SV028','Vũ Đăng Tài','2004-05-15',32,NULL,'SV028-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,2),
(243,'SV029','Võ Thị Thanh','2004-05-15',35,NULL,'SV029-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,2),
(244,'SV030','Đặng Minh Thắng','2004-05-15',36,NULL,'SV030-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,2),
(245,'SV031','Bùi Thị Trang','2004-05-15',39,NULL,'SV031-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,2),
(246,'SV032','Đỗ Anh Trung','2004-05-15',33,NULL,'SV032-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,2),
(247,'SV033','Hồ Văn Tuấn','2004-05-15',35,NULL,'SV033-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,2),
(248,'SV034','Ngô Thị Vân','2004-05-15',36,NULL,'SV034-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,2),
(249,'SV035','Dương Hữu Vinh','2004-05-15',39,NULL,'SV035-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,2),
(250,'SV036','Lý Thị Yến','2004-05-15',31,NULL,'SV036-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,2),
(251,'SV037','Đinh Quốc Bảo','2004-05-15',35,NULL,'SV037-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,2),
(252,'SV038','Trương Thị Châu','2004-05-15',36,NULL,'SV038-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,2),
(253,'SV039','Đoàn Văn Đông','2004-05-15',39,NULL,'SV039-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,2),
(254,'SV040','Mai Ngọc Duyên','2004-05-15',32,NULL,'SV040-INT3110',NULL,4,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,2),
(255,'SV011','Bùi Công Khang','2004-01-01',39,NULL,'SV011-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(256,'SV012','Đỗ Thanh Lan','2004-01-01',31,NULL,'SV012-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(257,'SV013','Hồ Xuân Long','2004-01-01',35,NULL,'SV013-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(258,'SV014','Ngô Thị Linh','2004-01-01',36,NULL,'SV014-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(259,'SV015','Dương Tiến Minh','2004-01-01',39,NULL,'SV015-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(260,'SV016','Lý Thị My','2004-01-01',32,NULL,'SV016-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(261,'SV017','Đinh Văn Nam','2004-01-01',35,NULL,'SV017-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,1),
(262,'SV018','Trương Ngọc Nga','2004-01-01',36,NULL,'SV018-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,1),
(263,'SV019','Đoàn Hữu Nhân','2004-01-01',39,NULL,'SV019-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,1),
(264,'SV020','Mai Thị Nhi','2004-01-01',33,NULL,'SV020-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,1),
(265,'SV041','Nguyễn Hữu Khoa','2004-05-15',35,NULL,'SV041-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,2),
(266,'SV042','Trần Thị Kiều','2004-05-15',36,NULL,'SV042-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,2),
(267,'SV043','Lê Công Lâm','2004-05-15',39,NULL,'SV043-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,2),
(268,'SV044','Phạm Thị Loan','2004-05-15',33,NULL,'SV044-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,2),
(269,'SV045','Hoàng Văn Lộc','2004-05-15',35,NULL,'SV045-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,2),
(270,'SV046','Huỳnh Thị Mến','2004-05-15',36,NULL,'SV046-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,2),
(271,'SV047','Phan Đức Nghĩa','2004-05-15',39,NULL,'SV047-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',4,2),
(272,'SV048','Vũ Thị Nguyệt','2004-05-15',31,NULL,'SV048-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',1,2),
(273,'SV049','Võ Văn Phúc','2004-05-15',35,NULL,'SV049-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',2,2),
(274,'SV050','Đặng Thị Thu','2004-05-15',36,NULL,'SV050-INT3220',NULL,12,NULL,'BINH_THUONG',NULL,'2026-09-11 15:07:16','2026-09-19 11:00:23',3,2),
(276,'SV026','Huỳnh Công Sơn','2004-05-15',36,NULL,'SV026-CSDL-H26',1,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,2),
(277,'SV024','Phạm Văn Quân','2004-01-01',31,NULL,'SV024-CSDL-H26',2,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,1),
(278,'SV020','Mai Thị Nhi','2004-01-01',33,NULL,'SV020-CSDL-H26',3,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,1),
(279,'SV012','Đỗ Thanh Lan','2004-01-01',31,NULL,'SV012-CSDL-H26',4,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,1),
(280,'SV005','Hoàng Minh Đạt','2004-01-01',35,NULL,'SV005-CSDL-H26',5,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,1),
(281,'SV046','Huỳnh Thị Mến','2004-05-15',36,NULL,'SV046-CSDL-H26',6,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,2),
(282,'SV027','Phan Thị Thảo','2004-05-15',39,NULL,'SV027-CSDL-H26',7,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,2),
(283,'SV010','Đặng Thị Hương','2004-01-01',36,NULL,'SV010-CSDL-H26',8,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,1),
(284,'SV030','Đặng Minh Thắng','2004-05-15',36,NULL,'SV030-CSDL-H26',9,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,2),
(285,'SV017','Đinh Văn Nam','2004-01-01',35,NULL,'SV017-CSDL-H26',10,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,1),
(286,'SV032','Đỗ Anh Trung','2004-05-15',33,NULL,'SV032-CSDL-H26',11,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,2),
(287,'SV022','Trần Quốc Phong','2004-01-01',36,NULL,'SV022-CSDL-H26',12,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,1),
(288,'SV013','Hồ Xuân Long','2004-01-01',35,NULL,'SV013-CSDL-H26',13,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,1),
(289,'SV004','Phạm Ngọc Dung','2004-01-01',32,NULL,'SV004-CSDL-H26',14,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,1),
(290,'SV040','Mai Ngọc Duyên','2004-05-15',32,NULL,'SV040-CSDL-H26',15,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,2),
(291,'SV039','Đoàn Văn Đông','2004-05-15',39,NULL,'SV039-CSDL-H26',16,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,2),
(292,'SV011','Bùi Công Khang','2004-01-01',39,NULL,'SV011-CSDL-H26',17,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,1),
(293,'SV025','Hoàng Thị Quỳnh','2004-01-01',35,NULL,'SV025-CSDL-H26',18,13,3,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,1),
(294,'SV036','Lý Thị Yến','2004-05-15',31,NULL,'SV036-LTJ-H26',1,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,2),
(295,'SV001','Nguyễn Văn An','2004-01-01',35,NULL,'SV001-LTJ-H26',2,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,1),
(296,'SV044','Phạm Thị Loan','2004-05-15',33,NULL,'SV044-LTJ-H26',3,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,2),
(297,'SV019','Đoàn Hữu Nhân','2004-01-01',39,NULL,'SV019-LTJ-H26',4,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,1),
(298,'SV034','Ngô Thị Vân','2004-05-15',36,NULL,'SV034-LTJ-H26',5,14,6,'CAM_THI','Nộp bài hộ người khác - phát hiện qua đối chiếu chữ ký','2026-09-17 09:15:00','2026-09-17 09:15:00',3,2),
(299,'SV049','Võ Văn Phúc','2004-05-15',35,NULL,'SV049-LTJ-H26',6,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,2),
(300,'SV042','Trần Thị Kiều','2004-05-15',36,NULL,'SV042-LTJ-H26',7,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,2),
(301,'SV031','Bùi Thị Trang','2004-05-15',39,NULL,'SV031-LTJ-H26',8,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,2),
(302,'SV029','Võ Thị Thanh','2004-05-15',35,NULL,'SV029-LTJ-H26',9,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,2),
(303,'SV021','Nguyễn Đức Oanh','2004-01-01',35,NULL,'SV021-LTJ-H26',10,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,1),
(304,'SV023','Lê Thị Phương','2004-01-01',39,NULL,'SV023-LTJ-H26',11,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,1),
(305,'SV043','Lê Công Lâm','2004-05-15',39,NULL,'SV043-LTJ-H26',12,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,2),
(306,'SV047','Phan Đức Nghĩa','2004-05-15',39,NULL,'SV047-LTJ-H26',13,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,2),
(307,'SV037','Đinh Quốc Bảo','2004-05-15',35,NULL,'SV037-LTJ-H26',14,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,2),
(308,'SV033','Hồ Văn Tuấn','2004-05-15',35,NULL,'SV033-LTJ-H26',15,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,2),
(309,'SV045','Hoàng Văn Lộc','2004-05-15',35,NULL,'SV045-LTJ-H26',16,14,6,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,2),
(310,'SV014','Ngô Thị Linh','2004-01-01',36,NULL,'SV014-MMT-H26',1,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,1),
(311,'SV050','Đặng Thị Thu','2004-05-15',36,NULL,'SV050-MMT-H26',2,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,2),
(312,'SV048','Vũ Thị Nguyệt','2004-05-15',31,NULL,'SV048-MMT-H26',3,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,2),
(313,'SV003','Lê Hữu Cường','2004-01-01',39,NULL,'SV003-MMT-H26',4,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,1),
(314,'SV028','Vũ Đăng Tài','2004-05-15',32,NULL,'SV028-MMT-H26',5,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,2),
(315,'SV038','Trương Thị Châu','2004-05-15',36,NULL,'SV038-MMT-H26',6,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,2),
(316,'SV006','Huỳnh Thị Giang','2004-01-01',36,NULL,'SV006-MMT-H26',7,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,1),
(317,'SV035','Dương Hữu Vinh','2004-05-15',39,NULL,'SV035-MMT-H26',8,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,2),
(318,'SV007','Phan Quốc Hải','2004-01-01',39,NULL,'SV007-MMT-H26',9,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,1),
(319,'SV009','Võ Anh Hùng','2004-01-01',35,NULL,'SV009-MMT-H26',10,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',2,1),
(320,'SV015','Dương Tiến Minh','2004-01-01',39,NULL,'SV015-MMT-H26',11,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',4,1),
(321,'SV016','Lý Thị My','2004-01-01',32,NULL,'SV016-MMT-H26',12,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',1,1),
(322,'SV018','Trương Ngọc Nga','2004-01-01',36,NULL,'SV018-MMT-H26',13,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,1),
(323,'SV002','Trần Thị Bình','2004-01-01',36,NULL,'SV002-MMT-H26',14,15,7,'BINH_THUONG',NULL,'2026-09-17 09:15:00','2026-09-17 09:15:00',3,1);
/*!40000 ALTER TABLE `thi_sinh` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `thong_bao`
--

DROP TABLE IF EXISTS `thong_bao`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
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
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `thong_bao`
--

LOCK TABLES `thong_bao` WRITE;
/*!40000 ALTER TABLE `thong_bao` DISABLE KEYS */;
INSERT INTO `thong_bao` VALUES
(1,'2026-09-08 16:57:28.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(2,'2026-09-08 16:57:40.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(3,'2026-09-08 17:06:23.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(4,'2026-09-08 17:06:32.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(5,'2026-09-08 17:22:20.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(6,'2026-09-08 17:23:10.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(7,'2026-09-08 17:23:17.000000','','HOAT_DONG_CRUD','Thao tac thanh cong','Hoat dong he thong',1),
(8,'2026-09-17 18:12:19.000000','\0','HOAT_DONG_CRUD','Da cap nhat ho so: GV003','Quan ly giang vien',1),
(9,'2026-09-17 18:12:31.000000','\0','HOAT_DONG_CRUD','Da cap nhat ho so: GV003','Quan ly giang vien',1);
/*!40000 ALTER TABLE `thong_bao` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'quanlykythi'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-09-19 11:00:47
