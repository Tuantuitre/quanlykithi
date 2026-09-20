# 02. Thiết kế CSDL

> File này được tạo mới theo yêu cầu ở `docs/01-kien-truc-he-thong.md` ("Xem thiết kế
> Entity chi tiết ở `02-thiet-ke-csdl.md`") — file này chưa tồn tại trong bản nộp trước
> đợt mở rộng (xem mục 5.3 `ke-hoach-mo-rong-dot-2.md`). Nội dung phản ánh CSDL SAU khi
> chạy `sql/02_migration_cleanup_seed.sql`.

## Bảng mới

### `khoa`
| Cột | Kiểu | Ghi chú |
|---|---|---|
| id | BIGINT PK | |
| ma_khoa | VARCHAR(20) UNIQUE | vd "CNTT" |
| ten_khoa | VARCHAR(150) | vd "Công nghệ thông tin" |
| created_at, updated_at | DATETIME | |

### `khoa_hoc`
| Cột | Kiểu | Ghi chú |
|---|---|---|
| id | BIGINT PK | |
| ten_khoa_hoc | VARCHAR(50) UNIQUE | vd "K18" |
| nam_bat_dau | INT NULL | |
| created_at | DATETIME | |

## Bảng thay đổi cột

### `nguoi_dung`
- `vai_tro` — thêm giá trị `QUAN_LY` (enum: `ADMIN`, `QUAN_LY`, `GIANG_VIEN`, `SINH_VIEN`).
- `chuc_vu_quan_ly` VARCHAR(20) NULL — chỉ có nghĩa khi `vai_tro = QUAN_LY`
  (`TRUONG_KHOA` / `PHO_KHOA`).
- `khoa_id` BIGINT NULL FK → `khoa.id` — khoa mà tài khoản QUAN_LY phụ trách (chỉ dùng để
  hiển thị/ghi log, không lọc dữ liệu — xem giả định G1).

### `giang_vien`
- `khoa` (VARCHAR, chuỗi tự do) → **đổi thành** `khoa_id` BIGINT NOT NULL FK → `khoa.id`.

### `thi_sinh`
- Thêm `khoa_id` BIGINT NULL FK → `khoa.id`.
- Thêm `khoa_hoc_id` BIGINT NULL FK → `khoa_hoc.id`.
- (`lop` giữ nguyên là cột chuỗi tự do — không tách bảng.)

### `ky_thi`
- Thêm `nam_hoc` VARCHAR(20) NULL — vd "2026-2027".
- Thêm `hoc_ky` VARCHAR(20) NULL — enum Java `HocKy`: `HOC_KY_1`, `HOC_KY_2`, `HOC_KY_HE`.
- Thêm `loai_ky_thi` VARCHAR(20) NULL — enum Java `LoaiKyThi`: `GIUA_KY`, `CUOI_KY`.
- Thêm `dot` VARCHAR(20) NULL — enum Java `Dot`: `DOT_1`, `DOT_2`.
- 4 cột trên NULL cho dữ liệu cũ, bắt buộc nhập cho kỳ thi mới (validate ở tầng Service).

### `nhat_ky_he_thong`
- `loai_nhat_ky` — thêm giá trị `HANH_VI_QUAN_LY` (song song `HANH_VI_ADMIN` đã có).

### `phan_cong_coi_thi`
- `vai_tro` — bỏ giá trị `GIAM_SAT` (chỉ ở tầng enum Java `VaiTroGiamThi`, cột DB là
  VARCHAR thường nên không cần ALTER; không có dữ liệu nào dùng giá trị này).

## Sơ đồ quan hệ (rút gọn)

```
khoa 1───N giang_vien
khoa 1───N thi_sinh
khoa 1───N nguoi_dung (vai_tro = QUAN_LY)
khoa_hoc 1───N thi_sinh

ky_thi 1───N ky_thi_mon_thi 1───N ca_thi 1───N thi_sinh
                                        └──N phan_cong_coi_thi──1 giang_vien
                                        └──N phan_cong_coi_thi──1 phong_thi

nguoi_dung 1───1 giang_vien (nguoi_dung_id, chỉ với vai_tro = GIANG_VIEN)
```

## Chuẩn hoá 3NF
Xem bảng đối chiếu "Trước / Sau / Lý do đạt 3NF" đầy đủ ở mục 5.2 của
`ke-hoach-mo-rong-dot-2.md` — tóm tắt: mọi cột chuỗi gộp nhiều ý nghĩa (khoa nhập tay,
tên kỳ thi gộp năm học/học kỳ/loại/đợt) đã được tách thành cột nguyên tử hoặc bảng FK
riêng, loại bỏ phụ thuộc lặp/không nhất quán chính tả.

### Đợt chuẩn hoá mới nhất — đã hoàn tất (xem `docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md`)
2 phụ thuộc bắc cầu còn sót đã được xử lý dứt điểm, cột chuỗi cũ **đã bị xoá vật lý**:
- `thi_sinh.lop_id`, `nguoi_dung.lop_id` — FK → `lop.id` (cột `lop` chuỗi không còn).
- `giang_vien.mon_giang_day_chinh_id` — FK → `mon_thi.id`, `NOT NULL` (cột
  `mon_giang_day_chinh` chuỗi không còn).

Entity `ThiSinh`/`NguoiDung`/`GiangVien` giữ nguyên `getLop()/setLop(String)` /
`getMonGiangDayChinh()/setMonGiangDayChinh(String)` (nay là field `@Transient`, tự
đồng bộ 2 chiều với FK qua lifecycle hook JPA) nên toàn bộ Service/DTO/Thymeleaf hiện
có không cần sửa. Chi tiết cơ chế, danh sách file đã sửa, và rủi ro chưa `mvn clean
compile` được trong sandbox: xem `05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md` mục 4.
