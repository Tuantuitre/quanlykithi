# Hệ thống Quản lý Tổ chức Kỳ thi Tập trung

Web app hỗ trợ tổ chức kỳ thi tập trung: quản lý kỳ thi, môn thi, phòng thi, giảng viên,
thí sinh; chia phòng thi tự động từ file Excel và phân công giảng viên coi thi.

## Công nghệ
- Java · Spring Boot · Spring MVC
- Spring Data JPA + MySQL
- Thymeleaf (server-side rendering)
- Spring Security (đăng nhập, phân quyền)
- Apache POI (import/export Excel)

## Cấu trúc thư mục tài liệu

```
.
├── AGENTS.md                                  # Chỉ dẫn cho AI agent (đọc trước tiên)
├── README.md                                  # File này
├── CHANGELOG.md                                # Nhật ký thay đổi
├── PROMPTS.md                                  # Prompt mẫu copy-paste cho Antigravity
└── docs/
    ├── 00-tong-quan.md                         # Actor, mục tiêu, lộ trình
    ├── 01-kien-truc-he-thong.md                # Kiến trúc, cấu trúc package
    ├── 02-thiet-ke-csdl.md                     # Entity & quan hệ CSDL
    ├── chuc-nang/                              # Đặc tả từng chức năng CRUD
    │   ├── 3.1-dang-nhap-phan-quyen.md
    │   ├── 3.2-quan-ly-ky-thi.md
    │   ├── 3.3-quan-ly-mon-thi.md
    │   ├── 3.4-quan-ly-phong-thi.md
    │   ├── 3.5-quan-ly-thi-sinh.md
    │   ├── 3.6-quan-ly-giang-vien.md
    │   ├── 3.7-xep-lich-ca-thi.md
    │   ├── 3.8-phan-cong-coi-thi-thu-cong.md
    │   ├── 3.9-tra-cuu-in-an.md
    │   ├── 3.10-thong-ke-bao-cao.md
    │   ├── 3.11-quan-ly-khoa.md
    │   └── 3.12-tong-quan-5-nam.md              # Tổng quan 5 năm cho QUẢN LÝ (mới)
    └── 04-chuc-nang-mo-rong-import-excel.md    # Chức năng nổi bật: import Excel →
                                                 # tự sắp xếp tên → chia phòng thi →
                                                 # chọn giảng viên coi thi
```

## Tổng quan hệ thống 5 năm (dữ liệu thật)

Chức năng cho vai trò QUẢN LÝ: `/quan-ly/tong-quan-5-nam` (đặc tả `docs/chuc-nang/3.12-tong-quan-5-nam.md`).
Màn hình **chỉ đọc dữ liệu thật đang có trong CSDL** — không còn dữ liệu mô phỏng, không có script sinh dữ liệu.
Năm học nào chưa có kỳ thi nào thì hiện "—" (biểu đồ để trống), không tự điền số.

```bash
# CSDL mới: import bản CSDL gốc (đã chuẩn hoá 3NF) rồi chuẩn hoá cột năm học (chạy lại nhiều lần an toàn)
mysql -u root -p --default-character-set=utf8mb4 < sql/quanlykythi_full_3nf.sql
mysql -u root -p --default-character-set=utf8mb4 quanlykythi < sql/06_backfill_nam_hoc.sql

# CSDL cũ từng nạp dữ liệu mô phỏng (06_du_lieu_mau_5_nam / quanlykythi_full_5nam): gỡ phần mô phỏng, giữ dữ liệu thật
mysqldump -u root -p quanlykythi > backup_truoc_khi_go.sql
mysql -u root -p --default-character-set=utf8mb4 quanlykythi < sql/07_go_du_lieu_mau_5_nam.sql
```

Muốn màn hình phủ đủ 5 năm thì CSDL phải có **lịch sử thật** của 5 năm đó. Lưu ý: ứng dụng chặn thêm thí sinh vào
ca thi đã qua, nên hồ sơ các kỳ thi cũ không nhập được qua giao diện/Excel — phải nạp bằng SQL từ danh sách thật của khoa.

## Bắt đầu phát triển với Antigravity (hoặc agent tương tự)

1. Mở thư mục project này trong Antigravity — agent sẽ tự đọc `AGENTS.md`.
2. Dùng lần lượt các prompt có sẵn trong `PROMPTS.md`, đi theo đúng thứ tự file trong `docs/`.
3. Luôn xem lại **Spec** và **Plan** mà agent sinh ra trước khi cho phép code (quy trình
   Specify → Plan → Implement mô tả trong `AGENTS.md`).
4. Sau mỗi chức năng hoàn thành, cập nhật `CHANGELOG.md`.

## Lộ trình phát triển
Xem mục "Lộ trình phát triển" ở cuối `docs/00-tong-quan.md`.

## Bảo mật (đã rà soát & vá — xem chi tiết đầy đủ trong kế hoạch bảo mật gốc)

Các hạng mục đã triển khai trong đợt vá này:

- **Xoá** `DebugController` (`/api/debug-auth` từng lộ hash mật khẩu admin cho mọi tài khoản đã đăng nhập).
- **Tắt lộ lỗi kỹ thuật**: `server.error.include-stacktrace/include-message: never`; `GlobalExceptionHandler` chỉ hiển thị thông điệp chung chung, log chi tiết ở server.
- **403 có ghi log**: `CustomAccessDeniedHandler` ghi mọi lần truy cập trái phép vào bảng `nhat_ky_he_thong` (loại `TRUY_CAP_TRAI_PHEP`) trước khi trả HTTP 403.
- **Vá Stored XSS** trong luồng thông báo: escape ở `ThongBaoService` (server) + dựng DOM bằng `textContent` thay vì `innerHTML` ở `layout/main.html` (client).
- **Chứng minh chống SQL Injection**: xem `docs/bao-mat/quy-tac-chong-sql-injection.md` và bộ test `src/test/java/com/truong/quanlykythi/security/SqlInjectionProofTest.java`.
- **Security headers + session management**: CSP cơ bản, `X-Frame-Options: DENY`, chống session fixation, giới hạn 1 phiên đăng nhập/tài khoản.
- **Khoá tài khoản tạm thời** sau 5 lần đăng nhập sai liên tiếp trong 15 phút.
- **Mật khẩu mạnh hơn**: tối thiểu 8 ký tự, có chữ hoa + số (khi đổi mật khẩu admin).
- **DB credentials** không còn hardcode — đọc từ biến môi trường `DB_USERNAME` / `DB_PASSWORD`.

### Chạy với HTTPS (để thấy ổ khoá HTTPS trên thanh địa chỉ)

Keystore demo tự ký đã có sẵn tại `src/main/resources/keystore.p12` (mật khẩu `changeit`,
tạo bằng lệnh bên dưới — chỉ dùng cho local/demo, KHÔNG dùng cho production):

```bash
keytool -genkeypair -alias quanlykythi -keyalg RSA -keysize 2048 -validity 365 \
  -storetype PKCS12 -keystore src/main/resources/keystore.p12 \
  -storepass changeit -dname "CN=localhost, OU=DEV, O=quanlykythi, C=VN"
```

Chạy ứng dụng với profile `https`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=https
# hoặc sau khi build: java -jar target/quanlykythi-0.0.1-SNAPSHOT.jar --spring.profiles.active=https
```

Sau đó mở `https://localhost:8443/login` — trình duyệt sẽ hiện ổ khoá HTTPS. Cổng 8080
tự động redirect sang HTTPS. Ở profile mặc định (không truyền `--spring.profiles.active=https`),
ứng dụng vẫn chạy HTTP thuần ở cổng 8081 như trước (dùng cho dev không cần TLS).

Lưu ý: trong triển khai production thực tế, TLS termination thường do Nginx/Apache/Load
Balancer đảm nhiệm phía trước — cách làm ở trên chỉ phục vụ demo/bài tập.

### Chạy bộ test bảo mật

```bash
mvn test -Dtest=SqlInjectionProofTest,ThongBaoXssEscapeTest
```
