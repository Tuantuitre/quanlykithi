# 04. Chức năng mở rộng: Import Excel → Tự động sắp xếp tên → Chia phòng thi → Chọn giảng viên coi thi

> Đây là chức năng trọng tâm của dự án — luồng phức tạp hơn CRUD thông thường, agent nên
> đọc kỹ toàn bộ file này trước khi lập Plan.

## 1. Mục đích
Thay vì nhập tay từng thí sinh, Admin chỉ cần tải lên 1 file Excel danh sách thí sinh
đăng ký thi → hệ thống tự động sắp xếp theo tên, chia đều vào các phòng thi, và
gợi ý/gán giảng viên coi thi — rút ngắn thời gian tổ chức thi từ hàng giờ xuống vài phút.

## 2. Actor
ADMIN.

## 3. Định dạng file Excel đầu vào (template)

| STT | Mã SV | Họ và tên | Ngày sinh | Lớp | Môn thi |
|---|---|---|---|---|---|
| 1 | 21010001 | Nguyễn Văn An | 01/01/2004 | CNTT1 | Cơ sở dữ liệu |

Cung cấp sẵn 1 file mẫu để người dùng tải về điền đúng cột (endpoint `GET
/admin/import/mau-excel`).

## 4. Luồng xử lý tổng quát

```
1. Chọn kỳ thi + môn thi/ca thi cần import
2. Upload file Excel (.xlsx)
3. Đọc & Validate (Apache POI)
   → sai định dạng cột / thiếu dữ liệu / trùng mã SV → đánh dấu lỗi
4. Preview: bảng xem trước, dòng lỗi bôi đỏ, cho phép sửa trực tiếp hoặc xoá dòng
5. Xác nhận → xử lý:
   a. Sắp xếp thí sinh theo tên
   b. Chia thí sinh vào các phòng thi theo sức chứa
   c. Chọn/gán giảng viên coi thi cho từng phòng
6. Lưu toàn bộ vào DB (1 transaction)
7. Xuất kết quả: danh sách phòng thi, giấy báo thi, bảng phân công coi thi
```

## 5. Chi tiết từng bước xử lý

### a) Sắp xếp theo tên (Vietnamese name sort)
Trong tổ chức thi ở Việt Nam, "sắp xếp theo tên" nghĩa là so sánh theo **tên gọi** (từ
cuối cùng của họ tên đầy đủ), không phải theo họ:
- Tách `hoTen` thành các từ, lấy từ cuối làm khoá so sánh chính
  (VD "Nguyễn Văn **An**" → khoá = "An").
- Nếu trùng tên, so sánh tiếp theo phần họ + tên đệm.
- Bỏ dấu tiếng Việt trước khi so sánh (dùng `java.text.Normalizer` + regex loại dấu) để
  thứ tự alphabet chính xác (Ă, Â đứng gần A...).
- Implement trong `util.VietnameseNameSortUtil` bằng `Comparator<ThiSinhImportDTO>`.

### b) Chia phòng thi tự động
- Lấy danh sách phòng đã cấu hình cho ca thi đó qua `CaThiPhongThi` (từ
  `3.7-xep-lich-ca-thi.md`) cùng `sucChua` của từng `PhongThi`.
- Sau khi đã sort, chia tuần tự theo sức chứa: 25 người đầu → Phòng 1, 25 người tiếp →
  Phòng 2...
- Đánh `soThuTuPhong` (số thứ tự trong phòng) tăng dần trong mỗi phòng.
- Nếu số thí sinh không chia hết, thuật toán cân bằng lại để không có phòng chỉ có 1–2
  người (dồn phòng cuối).

### c) Chọn giảng viên coi thi
- Lấy danh sách giảng viên **rảnh** trong khung giờ ca thi (chưa có `PhanCongCoiThi`
  trùng giờ).
- **Loại trừ** giảng viên trực tiếp giảng dạy môn thi đó (tránh xung đột lợi ích) — dựa
  trên trường `monGiangDayChinh` ở `GiangVien` (xem `3.6-quan-ly-giang-vien.md`).
- Thuật toán gán: **round-robin** theo số lần đã coi thi tích luỹ (ưu tiên người coi ít
  nhất) để đảm bảo công bằng khối lượng, đủ số giám thị/phòng theo cấu hình
  (VD 2 người/phòng: 1 chính + 1 phụ).
- Sau khi hệ thống gợi ý, Admin có thể **chỉnh sửa thủ công** trước khi lưu (dropdown
  đổi giảng viên từng phòng).

## 6. Quy tắc nghiệp vụ (Business rules)
- Không phòng nào vượt quá `sucChua`.
- Không giảng viên nào bị gán 2 phòng trùng khung giờ.
- Ưu tiên không gán giảng viên dạy chính môn thi làm giám thị môn đó (cấu hình bật/tắt
  được).
- Nếu số giảng viên khả dụng không đủ → hệ thống báo lỗi rõ ràng, không tự "ép" gán
  thiếu.
- Toàn bộ bước b, c, d chạy trong 1 `@Transactional` — lỗi ở bất kỳ đâu thì rollback
  toàn bộ, không lưu dữ liệu nửa chừng.

## 7. Thiết kế Class/Service

```java
// Đọc & validate Excel
ExcelImportService.readAndValidate(MultipartFile file): List<ThiSinhImportDTO>

// Sắp xếp tên tiếng Việt
VietnameseNameSortUtil.sortByFirstName(List<ThiSinhImportDTO>): List<ThiSinhImportDTO>

// Chia phòng
PhongThiAssignmentService.assignRooms(List<ThiSinhImportDTO> sorted, Long caThiId): Map<PhongThi, List<ThiSinhImportDTO>>

// Chọn giảng viên coi thi
GiangVienAssignmentService.assignInvigilators(Long caThiId, List<PhongThi> phongDaChia): Map<PhongThi, List<GiangVien>>

// Điều phối toàn bộ luồng
ImportExamOrchestratorService.processImport(file, caThiId): ImportResultDTO
```

## 8. DTO liên quan
- `ThiSinhImportDTO` (maSV, hoTen, ngaySinh, lop, dòng lỗi nếu có)
- `PreviewImportResponseDTO` (danh sách dòng hợp lệ + danh sách dòng lỗi)
- `ImportResultDTO` (danh sách phòng → thí sinh → giám thị, dùng để hiển thị kết quả &
  xuất file)

## 9. API Endpoint

| Method | Endpoint | Chức năng |
|---|---|---|
| GET | `/admin/import/mau-excel` | Tải file mẫu |
| GET | `/admin/ca-thi/{id}/import` | Trang upload |
| POST | `/admin/ca-thi/{id}/import/preview` | Đọc file, trả về bảng preview + lỗi |
| POST | `/admin/ca-thi/{id}/import/xac-nhan` | Chạy sort + chia phòng + gán GV, lưu DB |
| GET | `/admin/ca-thi/{id}/import/ket-qua` | Xem kết quả phân phòng/phân công |
| GET | `/admin/ca-thi/{id}/import/xuat-excel` | Xuất kết quả ra Excel |

## 10. Giao diện Thymeleaf
1. `import-upload.html` — chọn ca thi + chọn file.
2. `import-preview.html` — bảng dữ liệu, dòng lỗi tô đỏ
   (`th:class="${row.loi} ? 'table-danger' : ''"`), cho sửa inline.
3. `import-ket-qua-phong.html` — hiển thị theo tab từng phòng: danh sách thí sinh + tên
   giám thị, có dropdown đổi giám thị thủ công.
4. `import-xac-nhan-thanh-cong.html` — nút tải danh sách phòng thi / giấy báo thi.

## 11. Definition of Done
- Upload file mẫu đúng cột → preview hiển thị đúng, không lỗi.
- Upload file thiếu cột/dữ liệu sai → preview đánh dấu đúng dòng lỗi, không crash.
- Xác nhận import → thí sinh được sắp đúng thứ tự tên, chia phòng đúng sức chứa, mỗi
  phòng có đủ giám thị theo cấu hình, không giám thị nào trùng lịch.
- Toàn bộ Business rules ở mục 6 đều có test hoặc kiểm chứng thủ công trước khi báo
  hoàn thành.
