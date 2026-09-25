# Changelog

Định dạng dựa theo [Keep a Changelog](https://keepachangelog.com/vi/1.0.0/), dự án
tuân theo [Semantic Versioning](https://semver.org/lang/vi/).

## [Unreleased]
### Fixed
- **Màn hình "Tổng quan hệ thống 5 năm" báo lỗi 500 khi CSDL có thí sinh**: 2 câu JPQL trong `ThiSinhRepository` trả thiếu
  cột so với chỗ đọc trong `TongQuan5NamService` (đọc `row[3]` trên mảng 3 phần tử → `ArrayIndexOutOfBoundsException`).
  `thongKeThiSinhTheoKhoa` giờ trả `[kyThiId, khoaId, tenKhoa, lượt]` và dùng `LEFT JOIN` (thí sinh chưa gán khoa vào nhóm
  "Chưa xác định khoa" thay vì bị bỏ rơi); `topMonThiTheoLuotThiSinh` giờ trả `[id, maMon, tenMon, lượt]`. Khớp với
  `TongQuan5NamRepositoryTest` / `TongQuan5NamServiceTest` đã viết sẵn. **Chưa chạy `mvn test`** (sandbox không có Maven Central).

### Removed
- **Dữ liệu mô phỏng 5 năm học**: xoá `tools/gen_seed_5_nam.py`, `tools/existing_students.tsv`,
  `sql/06_du_lieu_mau_5_nam.sql`, `sql/06_xoa_du_lieu_mau_5_nam.sql`, `sql/quanlykythi_full_5nam.sql`. Màn hình chỉ đọc dữ liệu
  thật trong CSDL. Thêm `sql/07_go_du_lieu_mau_5_nam.sql` để gỡ phần mô phỏng khỏi CSDL đã nạp trước đó (đã thử trên
  MariaDB 10.11: từ bản có mô phỏng → về đúng dữ liệu thật; chạy 2 lần không đổi). Khôi phục `sql/quanlykythi_full_3nf.sql`
  và `sql/06_backfill_nam_hoc.sql` (dữ liệu thật).

### Added
- **Chức năng "Tổng quan hệ thống 5 năm" cho QUẢN LÝ** (`/quan-ly/tong-quan-5-nam`, `/in`, `/xuat-excel`; đặc tả
  `docs/chuc-nang/3.12-tong-quan-5-nam.md`): tổng hợp 5 năm học đã kết thúc gần nhất + năm học hiện tại — 6 KPI, 6 biểu đồ
  (quy mô, % cấm thi & phân công, học kỳ, khoa, phân công, lấp đầy phòng), bảng theo năm có YoY, Top giảng viên/môn/phòng,
  đoạn "mô tả tổng quan" tự sinh bằng luật (không gọi LLM), bản in và Excel 4 sheet (chống formula injection, ghi nhật ký).
  Mới: `NamHocUtil`, `TongQuan5NamService`, `MoTaTongQuanBuilder`, `TongQuan5NamExcelService`, `TongQuan5NamController`, 4 DTO,
  11 query GROUP BY (trả `List<Object[]>`, không N+1) thêm vào 4 repository, 2 view, mục menu + nút ở dashboard quản lý.
  Năm học suy từ ngày nếu `ky_thi.nam_hoc` NULL/sai định dạng; kỳ `DA_HUY` không tính; năm hiện tại không dùng để so sánh YoY.
  Test: `NamHocUtilTest`, `MoTaTongQuanBuilderTest`, `TongQuan5NamServiceTest`, `TongQuan5NamExcelServiceTest`,
  `TongQuan5NamRepositoryTest` (@DataJpaTest). **Lưu ý**: 29/30 test đơn vị đã chạy thật ngoài Maven (JDK 17 + Lombok, stub
  khung Spring; riêng test tạo workbook XSSF không chạy được vì thiếu schema POI trong sandbox); `TongQuan5NamRepositoryTest`
  và các view Thymeleaf CHƯA chạy được trong sandbox (không có Maven Central) — cần `mvn clean test` và mở thử màn hình.
- ~~**Dữ liệu mẫu 5 năm học**~~ — **đã gỡ**, xem mục Removed bên dưới.
- **Chuẩn hoá 3NF hoàn tất**: xoá vật lý cột chuỗi tự do `thi_sinh.lop`,
  `nguoi_dung.lop`, `giang_vien.mon_giang_day_chinh` — thay bằng khoá ngoại
  `lop_id`/`mon_giang_day_chinh_id` làm nguồn sự thật duy nhất. Thêm cột dự phòng
  `lop_nhap_tay` (`thi_sinh`, `nguoi_dung`, luôn NULL khi `lop_id` đã resolve được —
  không vi phạm 3NF) để không mất dữ liệu khi Excel import có Khoa để trống/không khớp
  (luồng có thật, xác nhận qua comment sẵn có trong `ExcelImportService`). Entity
  `ThiSinh`, `NguoiDung`, `GiangVien` giữ nguyên chữ ký `getLop()/setLop(String)`
  (Transient, tự đồng bộ với FK qua `@PrePersist/@PreUpdate/@PostLoad` +
  `ChuanHoaResolver` mới) nên ~30 file Service/DTO/Controller/Thymeleaf đang dùng các
  trường này không cần sửa. Sửa 2 query trong `ThiSinhRepository` tham chiếu thẳng cột
  `lop` cũ (bắt buộc, nếu không ứng dụng sập lúc khởi động). Đã rà soát thêm: không còn
  derived-query nào khác tham chiếu cột cũ, không có endpoint JSON nào serialize entity
  trực tiếp (an toàn với `lopRef` lazy-load), cảnh báo rõ rủi ro thứ tự deploy do
  `ddl-auto: update`. Migration: `sql/03_chuan_hoa_3nf.sql` (thêm FK song song, trigger
  tạm) → `sql/04_du_lieu_ky_thi_he_2026.sql` (dữ liệu) → `sql/05_drop_cot_chuoi_cu.sql`
  (xoá cột, thêm `lop_nhap_tay`, dọn trigger). Toàn bộ chuỗi migration + dump cuối
  (`sql/quanlykythi_full_3nf.sql`) đã round-trip test nhiều lượt trên MariaDB 10.11
  thật, 0 lỗi. **Lưu ý**: phần Java chưa `mvn clean compile` được (sandbox không có
  Maven/mạng Maven Central) — chạy build thử trước khi deploy production. Chi tiết đầy
  đủ: `docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md`.
- **Dữ liệu kỳ thi đã qua**: `sql/04_du_lieu_ky_thi_he_2026.sql` lấp đầy `ky_thi.id=5`
  ("Thi hè 2025-2026") thành 1 kỳ thi lại hoàn chỉnh — 3 môn (CSDL/LTJ/MMT), 3 ca thi
  đã hoàn thành (07/2026, trước thời điểm hiện tại), 48 thí sinh, phân công coi thi đầy
  đủ.

### Fixed
- **Critical bugfix**: Tất cả form cập nhật (PUT) trong toàn hệ thống gửi sai `_method=post` thay
  vì `_method=put` — Spring `HiddenHttpMethodFilter` không route được vào `@PutMapping` → 500
  Whitelabel Error. Đã fix JavaScript `openEditModal()`, `resetForm()`, và block `showEditId` trong
  5 template: `admin/tai-khoan/list.html`, `admin/phong-thi/list.html`, `admin/giang-vien/list.html`,
  `quan-ly/phong-thi/list.html`, `quan-ly/giang-vien/list.html`, `quan-ly/khoa/list.html`
  (gồm cả 2 form Khoa + KhoaHoc).

### Security
- **Critical**: xoá `DebugController` (`/api/debug-auth` lộ hash mật khẩu admin); tắt
  `server.error.include-stacktrace/include-message`; `GlobalExceptionHandler` không còn
  lộ `ex.getMessage()` ra view; xoá rule `permitAll()` thừa cho `/api/test-db`.
- **High**: vá Stored XSS trong luồng thông báo (`ThongBaoService` escape server-side,
  `layout/main.html` dùng `textContent` thay `innerHTML`); thêm hỗ trợ chạy HTTPS
  (profile `https`, keystore tự ký, redirect HTTP→HTTPS, cookie `Secure`/`HttpOnly`).
- **Medium**: `CustomAccessDeniedHandler` ghi log mọi lần truy cập trái phép (403) vào
  `nhat_ky_he_thong`; thêm security headers (CSP, X-Frame-Options); session management
  (chống fixation, giới hạn 1 phiên); DB credentials chuyển ra biến môi trường; khoá tài
  khoản tạm thời sau 5 lần đăng nhập sai/15 phút; hạ `logging.level.com.truong` về INFO.
- **Fix**: CSP ban đầu chặn nhầm các CDN mà giao diện đang dùng (Tailwind CSS, Google
  Fonts/Material Symbols, Chart.js, html2pdf.js, xlsx.js) khiến trang mất hết style và
  icon hiện chữ thô — đã bổ sung đúng các domain đó vào `script-src`/`style-src`/`font-src`.
- **Low**: tăng yêu cầu độ mạnh mật khẩu (≥8 ký tự, có hoa + số).
- Thêm `docs/bao-mat/quy-tac-chong-sql-injection.md` và bộ test chứng minh chống SQL
  Injection (`SqlInjectionProofTest`) + test chứng minh escape XSS (`ThongBaoXssEscapeTest`).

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
- **Quản lý thí sinh hiển thị/chỉnh sửa được cả ca thi đã qua, và trạng thái ca thi
  lưu trong CSDL không khớp với logic tính toán:**
  - `CaThi.getTrangThaiHienTai()` trước đây chỉ trả `CHUA_HOAN_THANH` mặc định khi
    "bây giờ" không nằm giữa giờ bắt đầu/kết thúc, nên một ca thi đã diễn ra xong từ
    lâu vẫn hiển thị "Chưa hoàn thành" nếu chưa có ai chốt tay. Đã sửa để tự nhận
    `HOAN_THANH` ngay khi qua giờ kết thúc; bổ sung `getThoiDiemBatDau()` /
    `getThoiDiemKetThuc()` / `isDaKetThucTheoThoiGian()`.
  - Thêm `CaThiService.dongCacCaThiDaKetThuc()` + `CaThiTrangThaiScheduler`
    (`@Scheduled` mỗi 5 phút, `@EnableScheduling`) để ép ghi `HOAN_THANH` xuống CSDL
    cho ca thi đã trôi qua, tránh dữ liệu lưu và logic hiển thị "đối lập" nhau. Gọi
    thêm ngay khi tải các màn quản lý ca thi/thí sinh để không phải chờ chu kỳ chạy.
  - `admin/thi-sinh/all-list.html` (Quản lý Tất cả Thí sinh): chỉ còn hiển thị các
    lượt đăng ký thuộc ca thi hiện tại/sắp tới (`ThiSinhService.findDangQuanLy`),
    không còn hiển thị ca thi đã qua (xem lịch sử ở `admin/thi-sinh/lich-su`); cột
    "Ca Thi" thêm năm vào ngày hiển thị (`dd/MM/yyyy` thay vì `dd/MM`).
  - `admin/thi-sinh/chi-tiet.html`: nhãn "Đang xem" trước đây gắn theo bản ghi lịch sử
    nào được bấm vào (có thể là ca thi đã qua rất lâu) — nay luôn tính lại theo thời
    gian thực, chỉ gắn đúng 1 dòng là ca thi sắp tới/đang diễn ra gần nhất
    (`ThiSinhService.timDangKyDangXemTheoMaSv`), đổi nhãn thành "Đang xem kỳ thi sắp
    tới"; nếu không còn ca thi nào sắp tới thì không dòng nào hiển thị nhãn.
  - `ThiSinhService.them()` / `sua()`: chặn thêm/sửa thí sinh nếu ca thi đã kết thúc
    (quá khứ); `admin/thi-sinh/list.html` ẩn nút sửa/xoá và form thêm/sửa, hiện banner
    "đã kết thúc — chỉ xem" khi ca thi đã đóng.
  - `admin/ca-thi/list.html`, `all-list.html`, `chi-tiet.html`: badge trạng thái ca
    thi đổi sang dùng `trangThaiHienTai` (tính real-time) thay vì cột `trangThai` lưu
    thô, để không hiển thị sai khi dữ liệu CSDL chưa kịp cập nhật.
  - `sql/03-fix-trang-thai-da-qua.sql`: script sửa dữ liệu cũ đang sai (vd. `ca_thi`
    id=2) và có thể chạy lại bất cứ lúc nào (dựa theo `NOW()`/`CURDATE()`, không
    hard-code id).
- **Chặn ép trạng thái kỳ thi lệch mốc thời gian thực tế (form Sửa/Tạo kỳ thi lưu
  "thành công" dù chưa tới ngày):**
  - `KyThiService.save()` trước đây lưu thẳng `trangThai` do Admin chọn trên form
    xuống CSDL, không đối chiếu với `ngayBatDau`/`ngayKetThuc`. Vì
    `KyThi.getTrangThaiThucTe()` không ghi đè giá trị `DA_KET_THUC` đã lưu (coi đây
    là trạng thái "chốt"), Admin có thể bấm lưu "Đã kết thúc" sớm và trạng thái này
    có hiệu lực ngay lập tức, kéo theo thu hồi phòng thi của toàn bộ thí sinh dù kỳ
    thi thực chất chưa diễn ra xong.
  - Thêm `KyThiService.kiemTraChuyenTrangThaiHopLe()`, ném `BusinessException`
    (controller đã bắt sẵn và hiển thị `errorMsg`, không còn báo "thành công" khi
    lưu thất bại) khi:
    - Chọn **"Đang tổ chức"** nhưng hôm nay còn trước ngày 01 của tháng chứa ngày
      bắt đầu (VD: kỳ thi bắt đầu 15/10 thì chỉ được mở sớm nhất từ 01/10).
    - Chọn **"Đã kết thúc"** nhưng hôm nay chưa qua ngày kết thúc kỳ thi.
  - Áp dụng cho cả tạo mới lẫn chỉnh sửa (không phân biệt trạng thái trước đó), vì
    cột `trangThai` là giá trị Admin chọn thủ công trên form.
  - `admin/ky-thi/form.html`: thêm ghi chú dưới dropdown "Trạng thái" giải thích quy
    tắc trên cho Admin biết trước khi lưu.
- **Chặn tiếp chiều "lùi" trạng thái: sửa một kỳ thi ĐÃ THỰC SỰ KẾT THÚC (đã qua
  ngày kết thúc) về lại "Đang tổ chức"/"Nháp" vẫn báo lưu thành công, khiến trang chủ
  (Dashboard) đếm/hiển thị kỳ thi đó theo trạng thái mới dù thực tế đã kết thúc:**
  - Nguyên nhân: `KyThiService.kiemTraChuyenTrangThaiHopLe()` (thêm ở mục trên) mới
    chỉ chặn chiều "tiến" (mở/kết thúc sớm), chưa chặn chiều lùi trạng thái ngược lại
    khi đã qua ngày kết thúc. Đồng thời `HomeController.adminDashboard()` và
    `admin/dashboard.html` (bảng "Kỳ thi gần đây") đang đọc thẳng cột `trangThai` thô
    trong CSDL thay vì `KyThi.getTrangThaiThucTe()` (trạng thái tính theo ngày) như
    `admin/ky-thi/list.html` đã làm đúng từ trước — nên khi cột thô bị ép lùi, trang
    chủ hiển thị/đếm sai theo giá trị mới đó.
  - `KyThiService.kiemTraChuyenTrangThaiHopLe()`: bổ sung chặn chọn **"Nháp"** hoặc
    **"Đang tổ chức"** khi hôm nay đã qua ngày kết thúc kỳ thi (ném `BusinessException`,
    không còn báo "thành công").
  - `HomeController.adminDashboard()`: đổi 2 số đếm "Đang tổ chức"/"Nháp" sang tính
    theo `KyThi.getTrangThaiThucTe()` của từng kỳ thi (thay vì
    `kyThiRepository.countByTrangThai()` đếm thẳng cột thô), để không bị lệch dù dữ
    liệu cũ trong CSDL (tạo trước khi có kiểm tra trên) có đang sai.
  - `admin/dashboard.html`: badge trạng thái ở bảng "Kỳ thi gần đây" đổi sang dùng
    `kt.trangThaiThucTe` thay vì `kt.trangThai` thô, đồng bộ với cách
    `admin/ky-thi/list.html` đang hiển thị.
  - `admin/ky-thi/form.html`: cập nhật lại ghi chú dưới dropdown "Trạng thái" để nêu
    thêm quy tắc không được lùi trạng thái sau khi đã qua ngày kết thúc.

## [0.6.0] - 2026-09-10
### Fixed
- **Lỗi trắng trang khi "Xem chi tiết" ở Lịch thi tổng thể** cho các kỳ thi đang tổ chức
  / đã kết thúc: `admin/lich-thi-tong-the/detail.html` và `admin/lich-thi/index.html`
  tham chiếu sai thuộc tính `monThi.tenMonThi` (không tồn tại trên entity `MonThi` —
  tên đúng là `tenMon`), khiến Thymeleaf ném lỗi giữa lúc render và trả về trang bị cắt
  cụt (trắng). Kỳ thi ở trạng thái "Nháp" không lỗi vì chưa có ca thi để lặp qua nên
  không chạm dòng lỗi. Đã sửa toàn bộ về `tenMon` và bọc thêm điều hướng an toàn
  (`?.`) cho các quan hệ lồng nhau (`phongThi`, `giangVien`) để tránh lỗi tương tự nếu
  dữ liệu thiếu quan hệ.
- Thứ tự Danh sách kỳ thi / Lịch thi tổng thể không theo năm: `KyThiService.findAll` /
  `search` không áp dụng sắp xếp, phụ thuộc thứ tự chèn của CSDL. Nay luôn sắp xếp
  `ngayBatDau DESC, id DESC` (kỳ thi mới nhất lên đầu trang), STT tự tính lại theo thứ
  tự hiển thị thay vì hiển thị `id` thô.
- Dữ liệu mẫu (`sql/00-database.sql`) dùng tên giả "Sinh viên 1"..."Sinh viên 50" cho cả
  bảng `nguoi_dung` và `thi_sinh` — đã thay bằng danh sách 50 họ tên tiếng Việt hợp lệ,
  giữ đúng ánh xạ mã SV ⇄ họ tên giữa 2 bảng.
- "Môn thi & Ca thi" ở menu trái chỉ là `javascript:alert(...)`, không phải trang thật —
  nay trỏ tới `/admin/mon-thi`, trang chọn kỳ thi rồi mới vào chi tiết môn thi/ca thi của
  kỳ đó (`/admin/ky-thi/{id}/mon-thi`).

### Added
- `KyThi.getTrangThaiThucTe()`: trạng thái kỳ thi tính theo thời gian thực (so ngày hiện
  tại với `ngayBatDau`/`ngayKetThuc`), theo đúng mẫu đã có sẵn ở `CaThi.getTrangThaiHienTai()`.
  Các màn hiển thị trạng thái kỳ thi (Danh sách kỳ thi, Lịch thi tổng thể) nay dùng giá
  trị này thay cho cột `trang_thai` tĩnh trong CSDL (chỉ giữ nguyên khi bị hủy thủ công —
  `DA_HUY`).
- **Xếp phòng tự động theo kỳ thi**: `POST /admin/thi-sinh/auto-assign` nay bắt buộc chọn
  1 kỳ thi (modal chọn kỳ thi trước khi xếp), chỉ xếp phòng cho thí sinh trong phạm vi kỳ
  thi đó (`CaThiRepository.findByKyThiMonThiKyThiId`) thay vì toàn bộ `ca_thi` trong hệ
  thống.
- **Thêm sinh viên thủ công** ở Quản lý thí sinh (`/admin/thi-sinh`): modal nhập tay
  mã SV/họ tên/ngày sinh/lớp (không cần có sẵn tài khoản Người dùng), chọn 1 kỳ thi rồi
  chọn nhiều môn thi/ca thi cùng lúc. Hệ thống tự kiểm tra và chặn nếu ca thi được chọn
  trùng giờ với ca thi khác đang chọn hoặc với các lượt đã đăng ký trước đó của sinh
  viên (`ThiSinhService.themThuCongNhieuCaThi`).
- **Tự động dọn xếp phòng khi kỳ thi kết thúc**: khi trạng thái kỳ thi chuyển sang
  "Đã kết thúc" (`KyThiService.save`), toàn bộ thí sinh của kỳ thi đó được trả phòng về
  "chưa xếp" (`ThiSinhService.xoaXepPhongTheoKyThi`) để phòng thi sẵn sàng cho kỳ sau.
  Lịch sử môn thi/ca thi đã đăng ký của thí sinh KHÔNG bị xoá, vẫn tra cứu được ở mục
  "Lịch sử thi".
- **Xem chi tiết thí sinh** (`/admin/thi-sinh/{id}/chi-tiet`): thông tin thí sinh + toàn
  bộ lịch sử các môn thi/kỳ thi đã đăng ký (theo mã SV).
- **Lịch sử thi theo kỳ thi** (`/admin/thi-sinh/lich-su`): chọn 1 kỳ thi, xem danh sách
  toàn bộ thí sinh đã dự thi trong kỳ thi đó.
- **Phân công giám thị bắt buộc chọn kỳ thi trước**: `/admin/phan-cong/all` nay yêu cầu
  chọn 1 kỳ thi trước khi hiển thị danh sách ca thi để chọn phòng/phân công giám thị,
  tránh liệt kê lẫn ca thi của nhiều kỳ thi khác nhau.

### Known limitations (chưa xử lý trong bản này)
- Ô tìm kiếm theo từ khoá ở `/admin/phan-cong/all` hiển thị trên giao diện nhưng
  controller chưa nhận/tham số `keyword` để lọc dữ liệu (hạn chế có từ trước, chưa thuộc
  phạm vi các yêu cầu lần này).
- "Import & Xếp phòng" ở menu trái vẫn là `javascript:alert(...)` (không thuộc danh sách
  yêu cầu lần này).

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

## Fix: Khoá chỉnh sửa sau khi Hoàn thành (2026-09-13)

1. **Phân công giảng viên** (`/admin/phan-cong/all`):
   - Sửa lỗi trạng thái luôn hiển thị cứng "Chờ phân công" cho mọi ca thi.
   - Trạng thái nay được tính đúng theo dữ liệu thực tế: "Đã hoàn thành" (khi ca thi đã Hoàn thành), "Đã phân công" (đã có giảng viên), "Chờ phân công" (chưa có ai).
   - Khi ca thi đã Hoàn thành: khoá hoàn toàn form thêm/gỡ phân công (cả giao diện lẫn tầng service `PhanCongCoiThiService`), chỉ cho phép xem lại.

2. **Môn thi & Ca thi**:
   - `CaThiService`: khoá sửa giờ thi, xoá ca thi, gán/gỡ phòng thi khi ca thi đã ở trạng thái Hoàn thành (tính theo thời gian thực tế, không chỉ dựa cột lưu CSDL).
   - Giao diện `ca-thi/list.html`, `ca-thi/phong-config.html` ẩn nút Chốt/Xoá/Gán phòng/Gỡ phòng và hiện icon khoá khi ca thi đã Hoàn thành.
   - `KyThiMonThiService`: không cho xoá môn thi khỏi kỳ thi nếu môn thi đó đã có ít nhất 1 ca thi Hoàn thành.
   - Giao diện `mon-thi/list.html` hiện badge "Đã hoàn thành" thay cho nút xoá khi môn thi đã có ca thi Hoàn thành. Danh sách kỳ thi (`ky-thi/list.html`) giữ nguyên, không thay đổi.
