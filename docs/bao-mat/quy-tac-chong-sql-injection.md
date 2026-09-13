# Quy tắc chống SQL Injection của project `quanlykythi`

> Trạng thái tại thời điểm rà soát: **không phát hiện SQL Injection cổ điển**. Toàn bộ
> `@Query` trong các Repository dùng JPQL tham số hoá (`:param` + `@Param`), không có
> `nativeQuery = true`, không dùng `JdbcTemplate`/`Statement` nối chuỗi tay, không dùng
> `Specification`/`CriteriaBuilder` ghép chuỗi thủ công.
>
> Bằng chứng: xem `src/test/java/com/truong/quanlykythi/security/SqlInjectionProofTest.java`
> — bộ test thử các payload SQL Injection kinh điển (`' OR '1'='1' --`, `UNION SELECT`,
> `; DROP TABLE ...`) vào `NhatKyHeThongRepository.timKiem(...)` và
> `NguoiDungRepository.findByMaNdAndVaiTro(...)`, khẳng định kết quả luôn rỗng/không đổi.

## Quy tắc bắt buộc (áp dụng cho mọi thay đổi sau này)

1. **Cấm** `@Query(nativeQuery = true)` trừ khi thật sự bắt buộc và đã review kỹ; nếu
   dùng, mọi giá trị người dùng nhập vẫn phải truyền qua `:param` + `@Param`, không nối
   chuỗi (`"..." + userInput + "..."`).
2. **Cấm** `JdbcTemplate`/`Statement`/`PreparedStatement` tự nối chuỗi SQL với giá trị từ
   request. Nếu cần `JdbcTemplate`, chỉ dùng `?` placeholder + tham số truyền riêng.
3. **Cấm** `String.format(...)` hoặc `+` để dựng câu JPQL/SQL động từ input người dùng.
4. Nếu cần lọc động nhiều điều kiện (ví dụ tìm kiếm nâng cao), dùng
   `Specification`/`CriteriaBuilder` với `criteriaBuilder.equal(...)`/`like(...)` nhận
   tham số qua `CriteriaBuilder`/`Predicate` — không dựng chuỗi JPQL bằng tay.
5. Mọi Pull Request thêm `@Query` mới bắt buộc kèm theo: (a) không có `nativeQuery=true`
   trừ khi giải thích lý do, (b) mọi biến người dùng nhập đều qua `:param`.
6. Khi thêm Repository/Controller mới nhận input tự do (tìm kiếm, lọc, path variable),
   nên bổ sung thêm 1 test case vào `SqlInjectionProofTest` theo mẫu đã có.

## Vì sao JPQL tham số hoá đã an toàn?

Với `:keyword` trong `@Query`, Hibernate biên dịch câu lệnh với placeholder thật sự (giống
`PreparedStatement`) — giá trị người dùng nhập luôn được xử lý như **dữ liệu** (một
literal string cần so khớp), không bao giờ được diễn giải như **một phần cú pháp SQL**.
Do đó chuỗi như `' OR '1'='1' --` chỉ được hiểu là "tìm chuỗi ' OR '1'='1' -- trong cột",
không làm thay đổi cấu trúc câu lệnh WHERE.
