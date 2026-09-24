# Prompt mẫu — dùng với Antigravity (Spec-Driven Development)

Mở Antigravity **tại thư mục gốc project** (nơi có `AGENTS.md`) rồi dùng lần lượt các
prompt dưới đây. Mỗi prompt tương ứng 1 bước trong lộ trình ở `docs/00-tong-quan.md`.
Sau **mỗi** bước (0–8), làm theo mục 9 để cập nhật `CHANGELOG.md`.

---

## 0. Khởi tạo project Spring Boot (chạy 1 lần đầu tiên)
```
Đọc file AGENTS.md và docs/01-kien-truc-he-thong.md.
Khởi tạo project Spring Boot với package gốc com.truong.quanlykythi, dùng Spring Web,
Spring Data JPA, Thymeleaf, MySQL Driver, Spring Security, Lombok, Validation.
Tạo đúng cấu trúc package như mô tả (config, controller, service, service.impl,
repository, entity, dto, util, exception). Chưa cần code logic nghiệp vụ ở bước này.

Cấu hình thêm trong application.yml:
- Bật spring.mvc.hiddenmethod.filter.enabled=true (bắt buộc để các form Thymeleaf gửi
  được PUT/DELETE như mô tả trong docs/chuc-nang/*.md, vì HTML form chỉ hỗ trợ GET/POST
  theo mặc định).
- Thêm sẵn resources/data.sql (rỗng, làm placeholder) để dùng seed dữ liệu mẫu ở bước 8.
```

## 1. Thiết kế & tạo toàn bộ Entity + Repository
```
Đọc file docs/02-thiet-ke-csdl.md.
Tạo toàn bộ Entity JPA (đúng quan hệ @OneToMany/@ManyToOne/@ManyToMany như mô tả) và
Repository (JpaRepository) tương ứng cho từng Entity.
Follow spec-driven-development: liệt kê Entity/Repository sẽ tạo (Plan) trước, chờ tôi
duyệt rồi mới tạo file.

Lưu ý: mục "Quan hệ giữa các bảng" ghi CaThi n–n PhongThi qua bảng trung gian, nhưng
danh sách Entity không liệt kê Entity trung gian nào cho quan hệ này (ThiSinh chỉ có
caThi_id và phongThi_id riêng lẻ). Nếu gặp mâu thuẫn này, DỪNG lại và hỏi tôi cách hiểu
đúng (VD: có cần tạo Entity CaThiPhongThi không, hay quan hệ n–n này chỉ suy ra gián
tiếp qua ThiSinh) trước khi tự ý thêm Entity mới.
```

## 2. Đăng nhập / phân quyền (làm trước để có thể test các chức năng sau)
```
Đọc file docs/chuc-nang/3.1-dang-nhap-phan-quyen.md.
Triển khai Spring Security: đăng nhập, phân quyền theo VaiTro (ADMIN, GIANG_VIEN),
mã hoá mật khẩu bằng BCryptPasswordEncoder.
Follow spec-driven-development, tạo spec + plan trước, chờ tôi duyệt trước khi code.
```

## 3. Từng chức năng CRUD (lặp lại cho mỗi file trong docs/chuc-nang/)
```
Đọc file docs/chuc-nang/3.2-quan-ly-ky-thi.md.
Triển khai đầy đủ Service, Controller, Thymeleaf view theo đúng endpoint và quy tắc
nghiệp vụ đã mô tả trong file.
Follow spec-driven-development, tạo spec + plan trước, chờ tôi duyệt trước khi code.
```
Đổi tên file cho từng chức năng còn lại theo đúng thứ tự:
`3.3-quan-ly-mon-thi.md` → `3.4-quan-ly-phong-thi.md` → `3.5-quan-ly-thi-sinh.md` →
`3.6-quan-ly-giang-vien.md` → `3.7-xep-lich-ca-thi.md` →
`3.8-phan-cong-coi-thi-thu-cong.md` → `3.9-tra-cuu-in-an.md` →
`3.10-thong-ke-bao-cao.md`.

## 4. Chức năng mở rộng — Import Excel (chia phòng + chọn giảng viên)
```
Đọc kỹ file docs/04-chuc-nang-mo-rong-import-excel.md.
Triển khai toàn bộ luồng: đọc & validate file Excel bằng Apache POI, sắp xếp thí sinh
theo tên tiếng Việt (so sánh theo từ cuối họ tên, bỏ dấu trước khi so sánh), chia phòng
thi tự động theo sức chứa từng phòng, chọn giảng viên coi thi theo round-robin có loại
trừ giảng viên dạy chính môn thi đó, lưu toàn bộ trong 1 transaction, cho phép xem/sửa
kết quả trước khi lưu, và xuất kết quả ra Excel.

Đây là tính năng chạm nhiều file — follow spec-driven-development, dùng subagent driven
development nếu có thể. Tạo spec + plan trước, chờ tôi duyệt trước khi code.

Sau khi code xong, viết ngay Unit Test cho VietnameseNameSortUtil, PhongThiAssignmentService
và GiangVienAssignmentService (đây là 3 lớp thuần logic, dễ test và là bằng chứng tốt khi
bảo vệ đồ án).
```

## 5. Chuẩn hoá giao diện Thymeleaf
```
Tạo layout dùng chung bằng Thymeleaf Layout Dialect (th:fragment cho header, sidebar,
footer) để mọi view kế thừa 1 layout duy nhất, tránh lặp HTML giữa các trang đã/sẽ tạo.

Dùng 1 bảng màu + font nhất quán cho toàn bộ giao diện: tông xanh navy làm chủ đạo, nền
và viền dùng màu trung tính (xám/trắng), màu semantic riêng cho trạng thái (thành công/
cảnh báo/lỗi) — không dùng màu sặc sỡ, phù hợp người dùng là giảng viên/cán bộ phòng đào
tạo. Build Tailwind CSS qua CLI rồi nhúng file CSS tĩnh vào /static (không dùng script
CDN), hoặc dùng Bootstrap 5 nếu muốn đơn giản hoá.

Đảm bảo các bảng dữ liệu dài (thí sinh, phân công coi thi) có phân trang (Pageable) và ô
tìm kiếm/lọc cơ bản.
```

## 6. Rà soát bảo mật (SQL Injection / XSS / CSRF)
```
Rà soát toàn bộ Repository và Service đã tạo từ bước 1–4:
- Không được nối chuỗi trực tiếp giá trị người dùng nhập vào câu lệnh SQL/JPQL, kể cả
  trong @Query(nativeQuery = true) hay JdbcTemplate — luôn dùng tham số hoá (:param hoặc
  ?, kèm setParameter/PreparedStatement). Method-name query và @Query dùng :param của
  Spring Data JPA đã an toàn mặc định, chỉ cần kiểm tra kỹ các query viết tay.
- Toàn bộ view Thymeleaf hiển thị dữ liệu người dùng nhập phải dùng th:text (tự động
  escape), không dùng th:utext trừ khi chắc chắn dữ liệu không đến từ input người dùng.
- Xác nhận Spring Security đã tự động chèn CSRF token vào các form POST/PUT/DELETE
  (kiểm tra input ẩn _csrf có trong HTML render ra).
- Viết tóm tắt các biện pháp trên thành 1 mục trong README.md (phần "Bảo mật") kèm 1 ví
  dụ query trước/sau khi tham số hoá, dùng làm bằng chứng khi bảo vệ đồ án.
```

## 7. Kiểm thử
```
Viết Unit Test (JUnit 5 + Mockito) cho tầng Service của các chức năng đã hoàn thành ở
bước 2–4, ưu tiên đúng các mục "Quy tắc nghiệp vụ" trong từng file docs/chuc-nang/*.md
(VD: không xoá kỳ thi đã có thí sinh, không phòng nào vượt sucChua, không giảng viên coi
2 phòng trùng giờ...).
Follow spec-driven-development: liệt kê case test sẽ viết (Plan) trước khi code test.
```

## 8. Hoàn thiện trước khi nộp / bảo vệ đồ án
```
1. Thêm dữ liệu mẫu vào resources/data.sql (đủ để demo: vài kỳ thi, môn thi, phòng thi,
   giảng viên, 1 file Excel mẫu để import thử).
2. Cập nhật README.md: hướng dẫn cấu hình application.yml (kết nối MySQL), lệnh chạy
   project, tài khoản đăng nhập mẫu cho từng vai trò.
3. Đối chiếu lại mục "Definition of Done" ở docs/04-chuc-nang-mo-rong-import-excel.md và
   từng file docs/chuc-nang/*.md, báo cáo rõ mục nào đã đạt / chưa đạt.
```

## 9. Sau khi hoàn thành mỗi bước ở trên
```
Cập nhật CHANGELOG.md: thêm 1 mục mới mô tả chức năng vừa hoàn thành, link tới file đặc
tả tương ứng trong docs/.
```

## 10. Bảo trì & sửa lỗi sau khi đã có bản chạy thật (batch 2026-09-10)
Khi hệ thống đã chạy thật với dữ liệu (không còn ở giai đoạn dựng khung ban đầu), các
prompt sửa lỗi/bổ sung tính năng theo phản hồi thực tế nên đi theo mẫu dưới đây — LUÔN
xác định rõ bug ở tầng nào (entity/service/controller/template) trước khi sửa, tránh sửa
"đại khái" ở template khi lỗi thật ra nằm ở service.

```
Đọc CHANGELOG.md mục [0.6.0] để biết các thay đổi gần nhất đã áp dụng cho hệ thống này.

Khi báo lỗi "trang trắng" / "trang trống" ở 1 màn hình cụ thể:
1. Xác định controller + template đang render màn đó.
2. Kiểm tra MỌI thuộc tính lồng nhau (a.b.c) trong template có khớp đúng tên field/getter
   trên entity thật không (không đoán theo tên hiển thị tiếng Việt) — đây là nguyên nhân
   phổ biến nhất gây lỗi giữa lúc render (SpelEvaluationException), vì response đã gửi
   một phần nên trình duyệt hiện trang trắng/cắt cụt thay vì trang lỗi rõ ràng.
3. Chỉ khi bước 2 không tìm ra bug mới xét tới nguyên nhân khác (lazy-loading ngoài
   transaction, dữ liệu NULL không được kiểm tra...).

Khi báo lỗi "trạng thái/số thứ tự không đúng thực tế":
- Ưu tiên tính theo thời gian thực (so ngày/giờ hiện tại) thay vì đọc cột trạng thái tĩnh
  đã lưu, theo đúng mẫu KyThi.getTrangThaiThucTe() / CaThi.getTrangThaiHienTai() đã có
  trong project — KHÔNG tạo thêm cơ chế tính trạng thái mới nếu 1 trong 2 mẫu trên đã đủ
  dùng.
- Với thứ tự hiển thị (STT, sắp xếp danh sách): sửa ở tầng Service (áp Sort cố định),
  không sửa bằng cách chèn dữ liệu theo thứ tự mong muốn hoặc sửa riêng ở từng Controller
  gọi Service đó — tránh out-of-sync giữa các màn cùng dùng 1 Service.

Sau khi sửa xong TỪNG hạng mục trong danh sách yêu cầu, cập nhật CHANGELOG.md ngay (không
dồn lại cập nhật 1 lần ở cuối) để tránh quên mục đã làm khi danh sách yêu cầu dài.
```


## 11. Chức năng "Tổng quan hệ thống 5 năm" cho QUẢN LÝ (đã triển khai — dùng khi cần mở rộng/sửa)

Đặc tả: `docs/chuc-nang/3.12-tong-quan-5-nam.md`. Quy trình Specify → Plan → duyệt → Implement → Verify.

```
Đọc AGENTS.md, docs/chuc-nang/3.12-tong-quan-5-nam.md và CHANGELOG.md (mục Unreleased).

Bối cảnh: chức năng /quan-ly/tong-quan-5-nam đã có (TongQuan5NamService, MoTaTongQuanBuilder,
TongQuan5NamExcelService, TongQuan5NamController, view quan-ly/tong-quan-5-nam/). Giáo viên yêu cầu dữ liệu
phải phủ kín 5 năm (đã có dữ liệu mẫu 2021-2022 … 2025-2026, đánh dấu '[DEMO-5NAM]').

Việc cần làm: <mô tả thay đổi>. TRƯỚC KHI code: rà lại tên field/getter thật của entity (đừng đoán), nêu
plan các file sẽ sửa, và chờ tôi duyệt.

Ràng buộc bắt buộc (giữ nguyên):
- Route dưới /quan-ly/** (ADMIN/GIANG_VIEN phải 403); tham số nhận dạng chuỗi rồi chuẩn hoá (soNam 3..5, khoaId
  không hợp lệ -> bỏ lọc); JPQL tham số hoá; không th:utext; dữ liệu xuống Chart.js bằng th:inline="javascript".
- Query GROUP BY theo tập kỳ thi, không N+1; kỳ DA_HUY không tính; năm học suy từ ngày nếu nam_hoc NULL/sai.
- Ca "đã diễn ra" = HOAN_THANH hoặc ngay_thi < hôm nay. Năm hiện tại không dùng để so sánh YoY.
- Mẫu số 0 -> "—", không hiện 0%/NaN. Excel: ô bắt đầu = + - @ phải có tiền tố '.
- Dữ liệu mẫu: sửa tools/gen_seed_5_nam.py rồi sinh lại (không sửa tay file SQL); chạy 2 lần không nhân đôi.
Cập nhật CHANGELOG.md sau từng hạng mục; chạy mvn clean test và báo kết quả thật.
```
