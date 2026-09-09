# 02. Thiết kế cơ sở dữ liệu (Entity)

## Danh sách Entity chính

| Entity | Mô tả | Trường chính |
|---|---|---|
| `NguoiDung` | Tài khoản đăng nhập | id, maNd, hoTen, email, matKhau, vaiTro (ADMIN, GIANG_VIEN, SINH_VIEN) |
| `GiangVien` | Hồ sơ giảng viên | id, maGV, hoTen, khoa, monGiangDayChinh, nguoiDung_id |
| `KyThi` | Kỳ thi (VD: Cuối kỳ HK1 2026-2027) | id, tenKyThi, ngayBatDau, ngayKetThuc, trangThai |
| `MonThi` | Danh mục môn học | id, maMon, tenMon, thoiLuongPhut |
| `KyThiMonThi` | Môn thi trong 1 kỳ thi cụ thể | id, kyThi_id, monThi_id, ngayThi |
| `PhongThi` | Danh mục phòng thi | id, tenPhong, sucChua |
| `CaThi` | 1 ca thi = 1 môn + 1 khung giờ | id, kyThiMonThi_id, gioBatDau, gioKetThuc |
| `CaThiPhongThi` | Cấu hình phòng nào được dùng cho 1 ca thi (làm trước khi có thí sinh — xem `3.7-xep-lich-ca-thi.md`) | id, caThi_id, phongThi_id |
| `ThiSinh` | Thí sinh trong 1 ca thi | id, maSV, hoTen, ngaySinh, lop, sbd, soThuTuPhong, caThi_id, phongThi_id |
| `PhanCongCoiThi` | Gán giảng viên vào phòng+ca | id, giangVien_id, caThi_id, phongThi_id, vaiTro (chính/phụ) |
| `LichSuImport` | Log các lần import Excel | id, tenFile, nguoiThucHien, thoiGian, ketQua |

## Quan hệ giữa các bảng

- `KyThi` **1—n** `KyThiMonThi` **1—n** `CaThi`
- `CaThi` **n—n** `PhongThi` **qua bảng trung gian `CaThiPhongThi`** — đây là bước cấu
  hình "ca thi này dùng những phòng nào" (làm ở `3.7-xep-lich-ca-thi.md`, **trước khi**
  có thí sinh, vì 1 ca thi có thể trải nhiều phòng).
- `ThiSinh` **n—1** `CaThi`, **n—1** `PhongThi` — đây là phòng **thực tế** thí sinh đó
  được xếp vào sau khi chia phòng (mục 4), và bắt buộc phải là 1 trong các `PhongThi` đã
  được cấu hình cho `CaThi` đó ở `CaThiPhongThi` (không được gán thí sinh vào phòng chưa
  cấu hình cho ca thi).
- `PhanCongCoiThi` **n—1** `GiangVien`, **n—1** `CaThi`, **n—1** `PhongThi`
- `GiangVien` **n—1** `NguoiDung` (1 tài khoản đăng nhập ứng với 1 hồ sơ giảng viên)

## Ràng buộc dữ liệu quan trọng
- `PhongThi.sucChua > 0`
- `CaThiPhongThi`: không được trùng cặp (`caThi_id`, `phongThi_id`)
- `ThiSinh.phongThi_id` phải thuộc tập `PhongThi` đã cấu hình trong `CaThiPhongThi` của
  `ThiSinh.caThi_id` tương ứng (kiểm tra ở tầng Service)
- `ThiSinh.maSV` không trùng trong cùng 1 `CaThi`
- `PhanCongCoiThi`: không được có 2 bản ghi cùng `giangVien_id` với 2 `CaThi` trùng
  khung giờ (ràng buộc kiểm tra ở tầng Service, không ép được bằng constraint DB thuần)
- `KyThi.trangThai` chỉ nhận 1 trong 3 giá trị: `NHAP`, `DANG_TO_CHUC`, `DA_KET_THUC`

Agent AI: khi tạo Entity JPA, dùng đúng tên trường/quan hệ ở trên. Nếu cần thêm cột
(VD: `createdAt`, `updatedAt`), có thể bổ sung nhưng không đổi tên các trường đã liệt kê
mà chưa hỏi người dùng.
