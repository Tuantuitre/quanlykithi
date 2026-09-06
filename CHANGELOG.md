# Changelog

Định dạng dựa theo [Keep a Changelog](https://keepachangelog.com/vi/1.0.0/), dự án
tuân theo [Semantic Versioning](https://semver.org/lang/vi/).

## [Unreleased]
### Added
- Khởi tạo bộ tài liệu đặc tả (`docs/`) cho hệ thống quản lý tổ chức kỳ thi tập trung.
- `AGENTS.md` — chỉ dẫn quy trình Spec-Driven Development cho AI agent.
- `PROMPTS.md` — prompt mẫu để triển khai từng chức năng qua Antigravity.
- `PROMPTS.md`: thêm bước 5 (chuẩn hoá giao diện Thymeleaf), bước 6 (rà soát bảo mật
  SQL Injection/XSS/CSRF), bước 7 (Unit Test), bước 8 (hoàn thiện trước khi nộp/bảo vệ).
- `02-thiet-ke-csdl.md`: thêm Entity `CaThiPhongThi` (bảng trung gian cấu hình phòng cho
  từng ca thi).
- `01-kien-truc-he-thong.md`: thêm mục "Bảo mật" (SQL Injection, XSS, CSRF, mật khẩu) và
  ghi chú bắt buộc bật `hiddenmethod.filter` cho PUT/DELETE.

### Fixed
- `02-thiet-ke-csdl.md`: sửa mâu thuẫn — quan hệ `CaThi` n–n `PhongThi` được ghi là "qua
  bảng trung gian" nhưng danh sách Entity trước đó không có entity trung gian nào; nay
  đã bổ sung `CaThiPhongThi` và làm rõ khác biệt với `ThiSinh.phongThi_id` (phòng thực tế
  của từng thí sinh).
- `docs/chuc-nang/3.7-xep-lich-ca-thi.md`: cập nhật để tham chiếu đúng entity
  `CaThiPhongThi` và bổ sung 2 endpoint gán/bỏ gán phòng cho ca thi.
- `docs/04-chuc-nang-mo-rong-import-excel.md`: cập nhật bước chia phòng để tham chiếu
  đúng `CaThiPhongThi` thay vì mô tả chung chung "phòng đã cấu hình".

## [0.5.0] - 2026-09-06
### Added
- **Phân công Giám thị (Thủ công)** theo `docs/chuc-nang/3.8-phan-cong-coi-thi.md`:
  - `PhanCongCoiThiController`, `PhanCongCoiThiService`
  - Giao diện `admin/phan-cong/form.html` gán Giám thị Chính / Phụ.
- **In ấn & Xuất báo cáo (Export Excel)**:
  - Tích hợp tính năng xuất danh sách thí sinh chia theo phòng (tại màn hình `Danh sách Ca thi`).
  - Tích hợp tính năng xuất phân công coi thi cho giảng viên (tại màn hình `Danh sách Kỳ thi`).

### Changed
- **Quản lý Thí Sinh (Sửa đổi logic)**:
  - Form thêm mới (AJAX): Lấy dữ liệu sinh viên dựa trên mã sinh viên (Gọi `/admin/api/sinh-vien/{maSv}`) để người dùng kiểm tra trước khi thêm.
  - Form sửa: Bỏ lựa chọn thay đổi phòng thi, họ tên, lớp; chỉ giữ lại trạng thái Cấm thi (kèm dropdown/input lý do cấm thi) và Bình thường.
- Đảm bảo luồng **Import Excel** gọi @Transactional an toàn.

### Fixed
- Lỗi import enum `VaiTroGiamThi` sai đường dẫn trong `PhanCongCoiThiService` và `PhanCongCoiThiController`.

## [0.4.0] - 2026-09-06
### Added
- **Import Excel (Spec 04)**: Tích hợp thư viện `Apache POI` để đọc file Excel danh sách thí sinh.
- Cung cấp API tải template mẫu động qua `ImportExcelController`.
- Giao diện Import Excel hoàn toàn mới: upload file bằng drag-and-drop.
- Tính năng **Preview (Xem trước)**: đọc dữ liệu từ file Excel và tự động đánh dấu các dòng hợp lệ / lỗi (thiếu dữ liệu, trùng mã SV).
- Tự động **Sắp xếp tên tiếng Việt**: Tách lấy tên chính, loại bỏ dấu và sắp xếp theo bảng chữ cái.
- Chức năng **Tự động chia phòng**:
  - Tự động lấy danh sách phòng thi cấu hình cho ca thi.
  - Phân bổ số lượng thí sinh vào phòng dựa trên `Sức chứa`.
- Chức năng **Tự động phân công giám thị (Spec 3.8)**:
  - Lấy danh sách giảng viên rảnh trong ngày (không trùng giờ coi thi ca khác).
  - Ưu tiên loại trừ giảng viên dạy chính môn thi đó.
  - Phân công random (round-robin) đủ 2 giám thị/phòng (1 chính, 1 phụ).
- `ImportExamOrchestratorService` xử lý toàn bộ logic chia phòng và lưu DB bên trong môi trường `@Transactional`.

## [0.3.1] - 2026-09-06
### Changed
- **Quản lý Thí Sinh (Spec 3.5) - Logic mới**:
  - Không cho phép nhập tay thông tin cá nhân. Bắt buộc tra cứu tự động qua Ajax từ bảng `nguoi_dung` bằng `maSv`.
  - Thay đổi tính năng "Sửa": chỉ cho phép cập nhật **Trạng thái thi** (Bình thường / Cấm thi) và **Lý do cấm thi** (có thể chọn "Khác" và tự nhập).
  - Cập nhật ràng buộc: chỉ được phép xoá thí sinh khỏi ca thi nếu ca thi chưa bắt đầu.
- **Database Schema**:
  - Thêm `ngay_sinh`, `lop` vào bảng `nguoi_dung`.
  - Thêm `trang_thai` (ENUM) và `ly_do_cam_thi` vào bảng `thi_sinh`.

## [0.3.0] - 2026-09-06
### Added
- **ThiSinhService** — nghiệp vụ đầy đủ theo [`docs/chuc-nang/3.5-quan-ly-thi-sinh.md`](docs/chuc-nang/3.5-quan-ly-thi-sinh.md):
  - Thêm thủ công thí sinh vào ca thi (`them`)
  - Sửa thông tin thí sinh (`sua`)
  - Xoá thí sinh (`xoa`)
  - Validate: maSV không trùng trong cùng CaThi
  - Validate: phòng thi chỉ định phải đã được cấu hình trong `CaThiPhongThi`
- **ThiSinhController** — 4 endpoint theo spec:
  - `GET /admin/ca-thi/{id}/thi-sinh` (danh sách + form thêm/sửa)
  - `POST /admin/ca-thi/{id}/thi-sinh` (thêm)
  - `POST /admin/thi-sinh/{id}/sua` (sửa)
  - `POST /admin/thi-sinh/{id}/xoa` (xoá)
- **`admin/thi-sinh/list.html`** — UI Tailwind mới:
  - Bảng thí sinh có phân trang (20 dòng/trang)
  - Cột SBD, phòng thi (badge), maSV, họ tên, ngày sinh, lớp
  - Form thêm ở cột phải (ẩn khi đang sửa)
  - Form sửa inline (hiện khi click Sửa, highlight xanh)
  - Panel thông tin phòng thi của ca này
- **ThiSinhDTO** — form binding với validation
- **`admin/ca-thi/list.html`** — thêm button "Thí sinh" cho mỗi ca thi

### Changed
- `ThiSinhRepository`: thêm `findByCaThiId`, `existsByCaThiIdAndMaSv`, `existsByCaThiIdAndMaSvAndIdNot`, `countByCaThiId`

### Fixed
- Build verified: `mvn compile` exit code 0.

## [0.2.0] - 2026-09-06
### Added
- **CaThiService** — xử lý nghiệp vụ đầy đủ theo [`docs/chuc-nang/3.7-xep-lich-ca-thi.md`](docs/chuc-nang/3.7-xep-lich-ca-thi.md):
  - CRUD Ca thi (tạo, sửa, xoá)
  - Gán / gỡ PhongThi cho CaThi
  - Kiểm tra trùng giờ cùng phòng cùng ngày thi (ràng buộc nghiệp vụ)
  - Kiểm tra không gán trùng cặp `(caThi_id, phongThi_id)` — unique constraint
- **CaThiController** — các endpoint theo spec 3.7:
  - `GET/POST /admin/ky-thi-mon-thi/{id}/ca-thi`
  - `POST /admin/ca-thi/{id}/xoa`
  - `GET /admin/ca-thi/{id}/phong-thi`
  - `POST /admin/ca-thi/{id}/phong-thi`
  - `POST /admin/ca-thi/{id}/phong-thi/{ctptId}/xoa`
- **UI nâng cấp Tailwind** cho các trang `ca-thi/list.html`, `ca-thi/phong-config.html`
- **`mon-thi/list.html`**: thêm cột "Ca thi" với link điều hướng tới danh sách ca thi

### Changed
- `CaThiRepository`: thêm `findByKyThiMonThiId()` và JPQL query `isPhongTrungGio()` để validate không trùng giờ
- `CaThiPhongThiRepository`: thêm `findByCaThiId()` và `existsByCaThiIdAndPhongThiId()`
- `PhongThiService`: thêm overload `findAll()` không có Pageable (dùng cho dropdown)

### Fixed
- Build verified: `mvn compile` exit code 0, không có lỗi biên dịch.

## [0.1.0] - 2026-09-06
### Added
- Khởi tạo project Spring Boot với cấu hình cơ sở dữ liệu MySQL và Spring Security.
- Triển khai toàn bộ Domain Model (11 Entity chính) theo thiết kế `docs/02-thiet-ke-csdl.md`.
- Triển khai Data Access Layer với Spring Data JPA repositories.
- Triển khai Service Layer xử lý nghiệp vụ cho tất cả các module.
- Tích hợp tính năng Import Excel, tự động chia phòng thi và tự động phân công giám thị theo `docs/04-chuc-nang-mo-rong-import-excel.md`.
- Xây dựng giao diện Controller và Thymeleaf Views dựa trên `stitch_exam_management_system/DESIGN.md` (bao gồm CSS System).
- Tích hợp thư viện Apache POI (xử lý Excel) và chuẩn hóa font Be Vietnam Pro.

### Changed
- Cập nhật luồng cấu hình phòng thi (CaThiPhongThi) thành một màn hình riêng trước khi import thí sinh để đảm bảo quá trình chia phòng có đủ dữ liệu.

### Fixed
- Đảm bảo logic tính điểm an toàn (đã bọc Transactional) cho toàn bộ thao tác thêm mới và chia phòng.

<!--
Mỗi khi hoàn thành 1 chức năng, thêm mục mới theo mẫu bên dưới rồi xoá comment này khi có
mục thật đầu tiên:

## [0.x.0] - YYYY-MM-DD
### Added
- Mô tả chức năng vừa hoàn thành, kèm link tới file đặc tả trong docs/
  (VD: hoàn thành "Quản lý kỳ thi" theo docs/chuc-nang/3.2-quan-ly-ky-thi.md)

### Changed
- Thay đổi so với đặc tả ban đầu (nếu có), lý do thay đổi.

### Fixed
- Lỗi phát hiện & đã sửa trong quá trình implement/verify.
-->
