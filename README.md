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
    │   └── 3.10-thong-ke-bao-cao.md
    └── 04-chuc-nang-mo-rong-import-excel.md    # Chức năng nổi bật: import Excel →
                                                 # tự sắp xếp tên → chia phòng thi →
                                                 # chọn giảng viên coi thi
```

## Bắt đầu phát triển với Antigravity (hoặc agent tương tự)

1. Mở thư mục project này trong Antigravity — agent sẽ tự đọc `AGENTS.md`.
2. Dùng lần lượt các prompt có sẵn trong `PROMPTS.md`, đi theo đúng thứ tự file trong `docs/`.
3. Luôn xem lại **Spec** và **Plan** mà agent sinh ra trước khi cho phép code (quy trình
   Specify → Plan → Implement mô tả trong `AGENTS.md`).
4. Sau mỗi chức năng hoàn thành, cập nhật `CHANGELOG.md`.

## Lộ trình phát triển
Xem mục "Lộ trình phát triển" ở cuối `docs/00-tong-quan.md`.
