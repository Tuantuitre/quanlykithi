# 00. Tổng quan hệ thống

> Agent AI: đọc file này đầu tiên để hiểu bối cảnh chung trước khi vào các file đặc tả
> chi tiết trong `chuc-nang/` hoặc `04-chuc-nang-mo-rong-import-excel.md`.

## Mục tiêu
Thay thế quy trình tổ chức thi thủ công (Excel rời rạc, chia phòng bằng tay) bằng một
web app tập trung, giúp phòng đào tạo tạo kỳ thi, xếp phòng, phân công giám thị và in
giấy báo thi nhanh, ít sai sót.

## Actor (vai trò)
| Vai trò | Quyền hạn |
|---|---|
| `ADMIN` (Cán bộ phòng đào tạo) | Toàn quyền: tạo kỳ thi, môn thi, phòng thi, import danh sách, phân công giám thị, xuất báo cáo |
| `GIANG_VIEN` | Xem lịch coi thi được phân công, xem danh sách thí sinh phòng mình coi |
| `SINH_VIEN` (mở rộng sau, chưa bắt buộc) | Tra cứu số báo danh, phòng thi, lịch thi của bản thân |

## Danh sách module
1. Đăng nhập / phân quyền
2. Quản lý kỳ thi
3. Quản lý môn thi
4. Quản lý phòng thi
5. Quản lý thí sinh
6. Quản lý giảng viên
7. Xếp lịch / ca thi
8. Phân công coi thi (thủ công)
9. Tra cứu & in ấn
10. Thống kê báo cáo
11. **Chức năng mở rộng:** Import Excel → tự sắp xếp tên → chia phòng thi → chọn giảng viên coi thi

Chi tiết từng module (1–10) nằm trong `chuc-nang/3.x-*.md`. Module 11 có file riêng vì
luồng phức tạp hơn CRUD thông thường: `04-chuc-nang-mo-rong-import-excel.md`.

## Lộ trình phát triển
| Giai đoạn | Nội dung |
|---|---|
| 1 | Setup project, thiết kế DB, entity, cấu hình Spring Security |
| 2 | CRUD danh mục: Kỳ thi, Môn thi, Phòng thi, Giảng viên |
| 3 | Quản lý thí sinh & ca thi thủ công |
| 4 | Chức năng mở rộng: Import Excel + auto chia phòng + auto phân công GV |
| 5 | Tra cứu, in ấn, thống kê báo cáo |
| 6 | Chuẩn hoá giao diện (layout dùng chung), rà soát bảo mật (SQL Injection/XSS/CSRF), kiểm thử (Unit Test), hoàn thiện & triển khai |
