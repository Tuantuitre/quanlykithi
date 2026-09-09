# AGENTS.md — Chỉ dẫn cho AI Agent (Antigravity / các coding agent khác)

File này agent đọc tự động khi mở project. Mục tiêu: ép agent làm theo quy trình
**Spec-Driven Development** (đặc tả trước, plan trước, code sau) thay vì "vibe code"
thẳng vào tính năng.

## Bối cảnh dự án
- **Tên:** Hệ thống Quản lý Tổ chức Kỳ thi Tập trung
- **Stack:** Spring Boot · Spring MVC · Spring Data JPA · Thymeleaf · MySQL · Spring Security · Apache POI (Excel)
- **Toàn bộ đặc tả nghiệp vụ nằm trong `docs/`.** Không code từ suy đoán — luôn đọc đúng
  file đặc tả tương ứng trước khi viết bất kỳ dòng code nào.

## Bản đồ tài liệu
| Cần làm gì | Đọc file nào |
|---|---|
| Hiểu tổng thể hệ thống, actor, roadmap | `docs/00-tong-quan.md` |
| Cấu trúc package, luồng request | `docs/01-kien-truc-he-thong.md` |
| Thiết kế Entity/DB, quan hệ | `docs/02-thiet-ke-csdl.md` |
| Từng chức năng CRUD cụ thể | `docs/chuc-nang/3.x-*.md` |
| Chức năng Import Excel (chia phòng, phân công GV) | `docs/04-chuc-nang-mo-rong-import-excel.md` |
| Prompt mẫu để dùng từng bước | `PROMPTS.md` |

## Quy trình bắt buộc (Specify → Plan → Implement → Verify)
1. **Specify** — đọc file đặc tả liên quan. Nếu thiếu thông tin hoặc mô tả mâu thuẫn,
   hỏi lại người dùng, KHÔNG tự bịa ra quy tắc nghiệp vụ.
2. **Plan** — trước khi sửa file, liệt kê rõ: Entity nào tạo/sửa, Repository, Service,
   Controller, View sẽ đụng tới. Trình bày plan này và **chờ người dùng duyệt** trước
   khi code, trừ khi được yêu cầu bỏ qua bước duyệt.
3. **Implement** — chỉ code sau khi plan được duyệt. Tuân thủ đúng cấu trúc package ở
   `docs/01-kien-truc-he-thong.md` và thiết kế entity ở `docs/02-thiet-ke-csdl.md`.
4. **Verify** — sau khi code xong, đối chiếu lại với mục "Quy tắc nghiệp vụ" trong file
   đặc tả, báo cáo tóm tắt thay đổi cho người dùng.
5. Với tính năng chạm từ 3 file trở lên (ví dụ chức năng Import Excel), ưu tiên dùng
   **subagent driven development** nếu Agent hỗ trợ, để tách nhỏ theo Task Implementer /
   Task Reviewer.

## Quy ước code
- Package gốc: `com.truong.quanlykythi`
  (`config`, `controller`, `service`/`service.impl`, `repository`, `entity`, `dto`, `util`, `exception`)
- Entity dùng annotation JPA chuẩn (`@Entity`, `@ManyToOne`, `@OneToMany`...), đặt tên
  tiếng Việt không dấu (VD: `KyThi`, `ThiSinh`, `PhongThi`, `PhanCongCoiThi`).
- Service viết dạng interface + `*Impl`.
- Controller trả về Thymeleaf view (không dùng REST JSON trừ khi file đặc tả yêu cầu rõ).
- Validate input ở tầng Service, không chỉ dựa vào validate phía client/Thymeleaf.
- Thao tác ghi nhiều bảng cùng lúc (VD: luồng import Excel ở mục 4) PHẢI bọc trong
  `@Transactional` — lỗi ở bất kỳ bước nào thì rollback toàn bộ.
- Mật khẩu mã hoá bằng `BCryptPasswordEncoder`, không lưu plain text.
- Không nối chuỗi giá trị người dùng nhập vào câu lệnh SQL/JPQL, kể cả trong
  `@Query(nativeQuery = true)` hay `JdbcTemplate` — luôn tham số hoá (`:param`/`?`) để
  tránh SQL Injection. Chi tiết checklist bảo mật ở `docs/01-kien-truc-he-thong.md`.
- View Thymeleaf hiển thị dữ liệu người dùng nhập dùng `th:text` (tự escape XSS), không
  dùng `th:utext` trừ khi chắc chắn dữ liệu không đến từ input người dùng.

## Không được làm
- Không tự thêm chức năng ngoài đặc tả trong `docs/` mà không hỏi trước.
- Không đổi cấu trúc entity đã mô tả ở `02-thiet-ke-csdl.md` nếu chưa xác nhận với người dùng.
- Không bỏ qua bước Plan để nhảy thẳng vào code với các tính năng chạm nhiều file.
- Không tự ý push/commit lên remote repository nếu người dùng chưa yêu cầu.

## Bảo trì hệ thống đang chạy thật (rút ra từ đợt sửa lỗi 2026-09-10)
- Khi người dùng báo "trang trắng"/"trang trống" ở 1 màn hình cụ thể: nghi ngờ đầu tiên
  là template Thymeleaf tham chiếu SAI tên field/getter trên entity (VD: gõ nhầm
  `monThi.tenMonThi` trong khi entity `MonThi` chỉ có field `tenMon`). Lỗi này ném ra
  giữa lúc render nên response đã gửi 1 phần → trình duyệt hiện trang trắng/cắt cụt thay
  vì trang lỗi rõ ràng, và chỉ xảy ra khi dữ liệu thực sự đi qua đúng dòng lỗi đó (nên có
  thể "chỗ này lỗi, chỗ khác giống vậy lại không lỗi" tuỳ dữ liệu). Luôn `grep` tên field
  trong entity thật trước khi kết luận nguyên nhân khác (lazy-loading, transaction...).
- Trạng thái hiển thị (kỳ thi, ca thi...) nên tính theo thời gian thực (so ngày/giờ hiện
  tại) thay vì chỉ đọc cột trạng thái tĩnh trong CSDL — xem mẫu đã có sẵn:
  `KyThi.getTrangThaiThucTe()`, `CaThi.getTrangThaiHienTai()`. Khi cần trạng thái thực tế
  ở 1 entity khác, tái dùng đúng mẫu này, không phát sinh cách tính mới.
- Thứ tự sắp xếp danh sách (STT, kỳ thi mới nhất lên đầu...) phải sửa ở tầng Service bằng
  `Sort` cố định, không sửa lẻ ở từng Controller — nhiều Controller có thể cùng gọi 1
  Service, sửa lẻ sẽ gây lệch thứ tự giữa các màn hình dùng chung dữ liệu.

## Sau khi hoàn thành 1 chức năng
Thêm 1 mục mới vào `CHANGELOG.md` theo định dạng Keep a Changelog, ghi rõ chức năng nào
vừa hoàn thành và link tới file đặc tả tương ứng trong `docs/`.
