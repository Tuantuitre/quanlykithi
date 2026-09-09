# 01. Kiến trúc hệ thống

## Luồng xử lý request

```
Request → Controller → Service (interface) → ServiceImpl → Repository (JPA) → MySQL
                              ↓
                        Thymeleaf View (trả về HTML)
```

## Cấu trúc package

```
com.truong.quanlykythi
├── config          (SecurityConfig, WebConfig)
├── controller
├── service
│   └── impl
├── repository
├── entity
├── dto
├── util             (VietnameseNameSortUtil, ExcelUtil...)
└── exception
```

## Quy ước bắt buộc
- Controller **không** chứa logic nghiệp vụ — chỉ nhận request, gọi Service, trả view/model.
- Toàn bộ logic nghiệp vụ nằm ở Service (interface + `*Impl`).
- Repository chỉ dùng Spring Data JPA (`JpaRepository<Entity, ID>`), không viết SQL thô
  trừ khi cần truy vấn phức tạp (dùng `@Query`).
- DTO dùng để truyền dữ liệu giữa Controller ↔ Thymeleaf khi cần khác cấu trúc Entity
  (VD: `ThiSinhImportDTO` ở chức năng import Excel).
- Exception nghiệp vụ nên có class riêng trong `exception/`, xử lý tập trung bằng
  `@ControllerAdvice`.
- Nhiều endpoint trong `docs/chuc-nang/*.md` dùng `PUT`/`DELETE` — bắt buộc bật
  `spring.mvc.hiddenmethod.filter.enabled=true` trong `application.yml` và thêm input
  ẩn `_method` trong các form Thymeleaf tương ứng (HTML form mặc định chỉ gửi GET/POST).
- Toàn bộ view Thymeleaf kế thừa 1 layout dùng chung (header/sidebar/footer bằng
  `th:fragment`), 1 bảng màu nhất quán (tông xanh navy chủ đạo, không sặc sỡ), phù hợp
  người dùng là giảng viên/cán bộ phòng đào tạo.

## Bảo mật (bắt buộc, áp dụng cho mọi chức năng)
- **SQL Injection:** không nối chuỗi giá trị người dùng nhập vào JPQL/SQL thô, kể cả
  trong `@Query(nativeQuery = true)` hay `JdbcTemplate` — luôn dùng tham số hoá
  (`:param` hoặc `?`). Method-name query và `@Query` dùng `:param` của Spring Data JPA
  đã an toàn mặc định.
- **XSS:** hiển thị dữ liệu người dùng nhập bằng `th:text` (tự escape); chỉ dùng
  `th:utext` khi chắc chắn dữ liệu không đến từ input người dùng.
- **CSRF:** để Spring Security tự chèn token vào các form POST/PUT/DELETE (không tắt
  `csrf()` trong `SecurityConfig` trừ khi có API riêng cho việc khác).
- **Mật khẩu:** mã hoá bằng `BCryptPasswordEncoder`, không lưu plain text.

Xem thiết kế Entity chi tiết ở `02-thiet-ke-csdl.md`.
