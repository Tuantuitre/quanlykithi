# 05. Chuẩn hoá 3NF & dữ liệu kỳ thi cũ

> **CẬP NHẬT: Giai đoạn 2 đã được thực hiện** (theo yêu cầu — xem mục 4 đã cập nhật).
> Cột chuỗi `thi_sinh.lop`, `nguoi_dung.lop`, `giang_vien.mon_giang_day_chinh` đã bị
> **xoá vật lý** khỏi CSDL, thay bằng khoá ngoại `lop_id` / `mon_giang_day_chinh_id`
> làm nguồn sự thật duy nhất — đây là 3NF "sạch" 100%, không còn cột nào dư thừa.
> Toàn bộ chuỗi migration (`hihihi.sql` → `03` → `04` → `05`) đã chạy thử **thành công
> trên MariaDB 10.11 thật**, kể cả bước xoá cột. Phần Java (entity + repository) cũng
> đã được sửa tương ứng và đóng gói trong file zip.
>
> **Giới hạn cần biết**: sandbox thực hiện việc này **không có Maven / không có mạng
> tới Maven Central**, nên phần Java **chưa được `mvn clean compile`**. Cách sửa (giải
> thích ở mục 4) được thiết kế cố tình để giảm rủi ro tối đa — chỉ sửa 6 file Java thay
> vì ~30 file, giữ nguyên mọi chữ ký `getLop()/setLop(String)` để code gọi nó không đổi
> — nhưng bạn vẫn nên chạy `mvn clean compile` (hoặc mở bằng Claude Code) trước khi
> deploy production, và đọc kỹ mục 4.4 "Rủi ro còn lại" bên dưới.

## 1. Đánh giá hiện trạng (trước khi sửa)

Đọc `docs/02-thiet-ke-csdl.md` cho thấy dự án **đã trải qua 1 đợt chuẩn hoá 3NF** ở
"đợt mở rộng" trước:
- `giang_vien.khoa` (chuỗi tự do) → đã đổi thành `khoa_id` FK → `khoa.id`. ✅ Đạt 3NF.
- `ky_thi.ten_ky_thi` (chuỗi gộp "Thi cuối kỳ HK1 2025-2026") → đã tách thành 4 cột
  nguyên tử `nam_hoc`, `hoc_ky`, `loai_ky_thi`, `dot`. ✅ Đạt 3NF.
- `thi_sinh` đã có `khoa_id`, `khoa_hoc_id` dạng FK riêng biệt. ✅ Đạt 3NF cho 2 cột này.

**Vi phạm 3NF còn sót lại** (phụ thuộc bắc cầu chưa được ràng buộc bằng khoá ngoại),
xác nhận bằng cách đối chiếu trực tiếp trên dữ liệu thật (`hihihi.sql`):

| Cột vi phạm | Phụ thuộc bắc cầu | Bằng chứng trên dữ liệu thật |
|---|---|---|
| `thi_sinh.lop` (VARCHAR) | `lop → khoa_id` không được ràng buộc qua bảng `lop` đã có sẵn | 209/209 dòng khớp đúng (lop, khoa_id) với bảng `lop` — nghĩa là dữ liệu ĐANG nhất quán, nhưng không có gì NGĂN nó lệch trong tương lai (không có FK/CHECK nào chặn) |
| `nguoi_dung.lop` (VARCHAR) | tương tự | hiện toàn `NULL` (chưa có tài khoản SINH_VIEN nào), nhưng field vẫn tồn tại và được đọc ở `ApiSinhVienController` |
| `giang_vien.mon_giang_day_chinh` (VARCHAR) | phải khớp `mon_thi.ten_mon` để tính năng loại trừ xung đột lợi ích khi phân công coi thi hoạt động đúng | 5/5 giá trị khớp `mon_thi.ten_mon`, nhưng không có FK nên 1 lần gõ sai chính tả là tính năng loại trừ xung đột sẽ âm thầm sai mà không ai biết |

Ngoài ra, rác schema (không phải lỗi 3NF nhưng nên dọn — phát sinh do `ddl-auto=update`
của Hibernate chồng lên script SQL tay):
- `nguoi_dung`: 2 ràng buộc FK khác tên (`FK5mbh0oqwdipdmdfvro6rxbs4v` và `fk_nd_khoa`)
  cùng trỏ `khoa_id → khoa.id`.
- `ca_thi_phong_thi`: 2 UNIQUE KEY khác tên (`uq_cathi_phongthi` và
  `UKtp6mj0vsvtspsvdjnu5sjohah`) cùng ràng buộc `(ca_thi_id, phong_thi_id)`.

## 2. Đã làm (Giai đoạn 1 — an toàn, không đổi 1 dòng Java nào)

File `sql/03_chuan_hoa_3nf.sql` (đã chạy thử OK trên MariaDB 10.11):

1. Thêm `lop_id` (FK → `lop.id`) song song vào `thi_sinh` và `nguoi_dung`; thêm
   `mon_giang_day_chinh_id` (FK → `mon_thi.id`) song song vào `giang_vien`. Cột chuỗi
   cũ **giữ nguyên** — toàn bộ entity, DTO, ~20 file Thymeleaf, câu `LIKE` tìm theo `lop`
   trong `ThiSinhRepository` không cần sửa gì.
2. Backfill dữ liệu cũ vào cột FK mới (đã kiểm chứng khớp 100%, xem bảng ở mục 1).
3. **Trigger** ở tầng CSDL để mọi INSERT/UPDATE về sau (kể cả từ code Java hiện tại,
   vốn không hề biết cột `lop_id` tồn tại) tự động đồng bộ:
   - `thi_sinh`/`nguoi_dung`: nếu `lop` là tên lớp mới chưa có trong danh mục → **tự
     tạo** dòng `lop` mới (đúng tinh thần "danh mục gợi ý" đã ghi trong Javadoc của
     `Lop.java`, không chặn luồng import Excel với lớp phát sinh).
   - `giang_vien`: `mon_giang_day_chinh` **bắt buộc** khớp đúng 1 `mon_thi.ten_mon` đã
     tồn tại, nếu không sẽ bị `SIGNAL` chặn ngay khi INSERT/UPDATE (đã test: cả 2 trường
     hợp chặn-sai và chấp nhận-đúng đều hoạt động đúng).
4. Dọn 2 cặp ràng buộc trùng lặp nêu ở mục 1.

**Kết quả kiểm chứng** (chạy thật, không phải suy luận):
- Nạp `hihihi.sql` → `03_chuan_hoa_3nf.sql` → `04_du_lieu_ky_thi_he_2026.sql` liên tiếp
  vào MariaDB 10.11: **0 lỗi**.
- `CHECK TABLE` toàn bộ 7 bảng liên quan: **OK**.
- 0 dòng mồ côi khoá ngoại (`orphan_ts_lop = 0`, `orphan_gv_mon = 0`).
- Test trigger trực tiếp: insert `thi_sinh` với lớp `"CNTT99"` chưa từng có → tự tạo
  `lop.id=46` và gán đúng `lop_id`; insert `giang_vien` với môn không tồn tại → bị chặn
  đúng thông báo lỗi; insert với môn hợp lệ → gán đúng `mon_giang_day_chinh_id`.

## 3. Vì sao KHÔNG sửa cả ~30 file gọi `.lop`/`.monGiangDayChinh`

Cột `lop`/`mon_giang_day_chinh` được đọc/ghi trực tiếp tại 13 file Service/
Controller/Repository, 4 DTO, và 17 template Thymeleaf. Sửa type ở tất cả 30+ nơi này
(String → entity Lop/MonThi) mà không build thử được (sandbox không có Maven/mạng tới
Maven Central) là rủi ro thật.

**Cách đã chọn**: giữ nguyên `getLop()/setLop(String)` và
`getMonGiangDayChinh()/setMonGiangDayChinh(String)` — tức 30 file gọi nó **không đổi 1
dòng nào và không cần biên dịch lại theo type mới** — nhưng bên trong entity, field này
đổi thành `@Transient` (không còn là cột CSDL) và có thêm 1 field FK thật
(`lopRef`/`monGiangDayChinhRef`) được entity tự đồng bộ 2 chiều ở
`@PrePersist/@PreUpdate` (ghi xuống) và `@PostLoad` (đọc lên). Vậy nên phạm vi sửa chỉ
còn **6 file** — xem mục 4.1.

## 4. Giai đoạn 2 — ĐÃ THỰC HIỆN: xoá cột chuỗi, dùng FK làm nguồn sự thật duy nhất

### 4.1. Danh sách file đã sửa

1. **`entity/support/ChuanHoaResolver.java`** (file mới) — bridge tĩnh cho phép entity
   JPA (vốn không được Spring quản lý vòng đời, không `@Autowired` trực tiếp được) gọi
   tới `LopRepository`/`MonThiRepository`/`KhoaRepository` ngay trong lifecycle hook.
   3 phương thức: `resolveOrCreateLop` (cho `ThiSinh` — tự tạo lớp mới nếu chưa có,
   đúng tinh thần "danh mục gợi ý"), `resolveLopKhongTuTao` (cho `NguoiDung` — không tự
   tạo), `resolveMonThiBatBuoc` (cho `GiangVien` — ném `IllegalArgumentException` nếu
   không khớp `mon_thi` nào, thay cho `SIGNAL` ở trigger cũ).
2. **`entity/ThiSinh.java`** — `lop` đổi `@Transient`; thêm
   `@ManyToOne @JoinColumn(name="lop_id") private Lop lopRef;`; `@PrePersist/@PreUpdate`
   gọi `dongBoLopRef()` (dùng `this.khoa.getId()` + `this.lop` → resolve `lopRef`);
   `@PostLoad` nạp ngược `this.lop = lopRef.getTenLop()`.
3. **`entity/NguoiDung.java`** — y hệt mẫu trên, dùng `resolveLopKhongTuTao`.
4. **`entity/GiangVien.java`** — `monGiangDayChinh` đổi `@Transient`; thêm
   `monGiangDayChinhRef` (FK → `mon_thi`); `@PrePersist/@PreUpdate` resolve bắt buộc.
5. **`repository/LopRepository.java`** — thêm `findByKhoaIdAndTenLop`,
   `findFirstByTenLop` (dùng bởi `ChuanHoaResolver`).
6. **`repository/MonThiRepository.java`** — thêm `findByTenMon`.
7. **`repository/ThiSinhRepository.java`** — 2 chỗ **bắt buộc phải sửa** vì tham chiếu
   thẳng cột `lop` ở tầng JPQL/derived-query (nếu không sửa, ứng dụng **sập ngay lúc
   khởi động** — Spring Data không tự suy ra query từ 1 field `@Transient` được):
   - `countByLop(String)` — Spring Data không tự suy luận được nữa → viết lại bằng
     `@Query("SELECT COUNT(t) FROM ThiSinh t WHERE t.lopRef.tenLop = :lop")`, **giữ
     nguyên tên phương thức** nên `LopService.java` (nơi gọi duy nhất) không cần sửa.
   - Câu tìm kiếm `timKiemDangQuanLy` (JPQL native trong file) — `t.lop` → phải dùng
     `LEFT JOIN t.lopRef lr` + `lr.tenLop` (KHÔNG dùng path ngầm định `t.lopRef.tenLop`
     trực tiếp trong `WHERE`, vì quan hệ `lopRef` nullable sẽ sinh INNER JOIN, loại hẳn
     thí sinh chưa có lớp khỏi kết quả kể cả khi không lọc theo lớp — khác hành vi cột
     chuỗi cũ). Đã sửa dùng `LEFT JOIN` để giữ đúng hành vi cũ.
8. **`sql/05_drop_cot_chuoi_cu.sql`** (file mới) — `ALTER TABLE ... DROP COLUMN lop`
   (thi_sinh, nguoi_dung), `DROP COLUMN mon_giang_day_chinh` (giang_vien, đồng thời set
   `mon_giang_day_chinh_id NOT NULL`), và `DROP` 6 trigger của
   `03_chuan_hoa_3nf.sql` (không còn cần vì cột nguồn đã bị xoá, việc đồng bộ nay do
   entity đảm nhiệm).

**Đã kiểm chứng bằng MariaDB thật**: chạy `hihihi.sql → 03 → 04 → 05` liên tiếp, dump
lại (`quanlykythi_full_3nf.sql`), rồi **import lại từ đầu** (round-trip) — 0 lỗi cả 2
lượt. `DESCRIBE thi_sinh` xác nhận cột `lop` đã biến mất, chỉ còn `lop_id`. Join
`giang_vien ⋈ mon_thi` qua `mon_giang_day_chinh_id` cho kết quả đúng.

### 4.2. KHÔNG sửa (và vì sao không cần)

3 DTO (`ThiSinhDTO`, `ThiSinhImportDTO`, `ThiSinhManualAddDTO`, `GiangVienDTO`), 8
Service (`ExcelImportService`, `ExportDataService`, `ExportExcelService`,
`ImportExamOrchestratorService`, `ThiSinhService`, `GiangVienService`,
`GiangVienAssignmentService`), 2 Controller, 17 template Thymeleaf — **không sửa gì**,
vì `getLop()/setLop(String)`/`getMonGiangDayChinh()/setMonGiangDayChinh(String)` vẫn
tồn tại với đúng chữ ký cũ (chỉ khác là giờ lấy/ghi qua `lopRef`/`monGiangDayChinhRef`
thay vì cột CSDL trực tiếp).

### 4.3. Bắt buộc thứ tự triển khai

Deploy code Java mới **TRƯỚC**, chạy `05_drop_cot_chuoi_cu.sql` **SAU**. Nếu chạy `05`
trước khi deploy code mới, bản code CŨ (đang map `lop` là 1 `@Column` thật) sẽ lỗi ngay
vì cột không còn tồn tại.

### 4.4. Rủi ro còn lại (nói thẳng)

- **Chưa `mvn clean compile` được** (sandbox không có Maven/mạng Maven Central) — mọi
  thay đổi Java ở trên đã được rà soát kỹ bằng tay (kiểm tra tên field, kiểu dữ liệu,
  import, chữ ký phương thức khớp với các phiên bản gốc), nhưng **bạn nên chạy
  `mvn clean compile` (hoặc mở project bằng Claude Code) trước khi deploy production**.
- Trường hợp biên "lớp có nhập nhưng Khoa để trống/không khớp" (Excel import) **đã được
  xử lý** bằng cột `lop_nhap_tay` — xem mục 4.5. Không còn lỗ hổng mất dữ liệu đã biết.

### 4.5. Rà soát chức năng khác sau khi đổi SQL (theo yêu cầu kiểm tra thêm)

Sau khi hoàn tất 4.1-4.4, đã rà lại toàn bộ ~30 file còn lại (Controller, Service,
Repository khác) để tìm chỗ nào bị ảnh hưởng dây chuyền bởi việc xoá cột — phát hiện và
đã xử lý:

- **`ThiSinhRepository`** (2 chỗ, đã sửa — xem 4.1 mục 7): `countByLop` (derived query
  tên phương thức) và câu tìm kiếm `timKiemDangQuanLy` (JPQL native trong file) tham
  chiếu thẳng cột `lop` cũ → nếu không sửa, **ứng dụng sập ngay lúc khởi động**.
- **Rủi ro triển khai do `spring.jpa.hibernate.ddl-auto: update`** (cấu hình có thật
  trong `application.yml`): nếu deploy code Java mới **trước khi** chạy migration `03`,
  Hibernate sẽ tự tạo cột `lop_id` rỗng (không backfill) → toàn bộ tên lớp "biến mất"
  trên giao diện cho tới khi từng thí sinh được lưu lại. **Bắt buộc đúng thứ tự**: chạy
  `03`+`04` trước (an toàn, không cần code mới), deploy code Java mới, rồi mới chạy `05`
  (xem mục 6).
- **Lỗ hổng dữ liệu thật trong luồng Excel import** (phát hiện quan trọng nhất): comment
  có sẵn trong chính `ExcelImportService.java` xác nhận cột "Khoa" khi import là **tuỳ
  chọn, để trống hoặc không khớp thì KHÔNG chặn import** — nghĩa là 1 dòng thí sinh có
  thể có `lop` (chuỗi) nhưng không có `khoa` khớp, và đây là luồng **thật, thường xuyên
  xảy ra**, không phải edge case hiếm. Với thiết kế FK thuần tuý ban đầu (không có
  `lopNhapTay`), trường hợp này sẽ làm **mất tên lớp** sau khi lưu (vì không đủ căn cứ
  tạo `Lop` mới - bảng `lop` yêu cầu `khoa_id NOT NULL`). → Đã thêm cột dự phòng
  `lop_nhap_tay` (`thi_sinh`, `nguoi_dung`) để giữ đúng chuỗi đã nhập trong trường hợp
  này. Cột này **không vi phạm 3NF**: nó luôn NULL khi `lop_id` đã resolve được (không
  trùng lặp dữ liệu với `lop.ten_lop`), chỉ giữ giá trị đúng lúc CSDL thật sự chưa đủ
  thông tin để chuẩn hoá — về bản chất là 1 thuộc tính độc lập ("chuỗi thô đã nhập"),
  không phải bản sao của thuộc tính nào khác.
- Đã kiểm tra không còn method derived-query nào khác (ở `NguoiDungRepository`,
  `GiangVienRepository`) tham chiếu `lop`/`monGiangDayChinh`.
- Đã kiểm tra không có `@RestController`/`ResponseEntity<...>` nào trả `ThiSinh`/
  `NguoiDung`/`GiangVien` trực tiếp làm JSON (rủi ro `LazyInitializationException` khi
  Jackson serialize `lopRef` lazy) — toàn bộ endpoint JSON đều dựng `Map`/DTO thủ công,
  gọi qua getter, nên an toàn.
- `ExportDataService`, `ExportExcelService` chỉ gọi `ts.getLop()` (không đụng cột DB
  trực tiếp) — an toàn, không cần sửa.

## 5. Dữ liệu kỳ thi đã qua (đã làm xong, không cần Giai đoạn 2)

`ky_thi.id=5` ("Thi hè 2025-2026", `trang_thai=DA_KET_THUC`, 2026-07-01 → 2026-07-15)
trong dữ liệu gốc chỉ là 1 dòng trống (không có môn/ca thi/thí sinh nào). File
`sql/04_du_lieu_ky_thi_he_2026.sql` lấp đầy thành 1 kỳ thi lại (resit) hoàn chỉnh, toàn
bộ mốc thời gian đều **ở quá khứ so với "hiện tại"**:

| Môn | Ngày thi | Ca | Phòng | Giám thị | Số thí sinh | Trạng thái |
|---|---|---|---|---|---|---|
| Cơ sở dữ liệu | 2026-07-02 | 07:30–09:00 | A103 | GV001, GV002 | 18 | Đã hoàn thành |
| Lập trình Java | 2026-07-05 | 07:30–09:00 | B203 | GV003, GV004 | 16 (1 cấm thi) | Đã hoàn thành |
| Mạng máy tính | 2026-07-08 | 07:30–09:00 | C301 | GV005, GV006 | 14 | Đã hoàn thành |

Thí sinh lấy từ đúng roster 50 sinh viên đã có sẵn trong hệ thống (không bịa mã sinh
viên mới), số báo danh dạng `SVxxx-<MÔN>-H26` để phân biệt với lượt thi chính ở
`ky_thi.id=1`. Toàn bộ `ca_thi.trang_thai='HOAN_THANH'`, `phan_cong_coi_thi.trang_thai
='DA_HOAN_THANH'` — khớp với logic tính trạng thái thực tế `CaThi.getTrangThaiHienTai()`
(đã đọc code, ca thi tháng 7/2026 chắc chắn được tính là đã qua so với hiện tại).

## 6. Cách áp dụng

**Cài mới hoàn toàn** (khớp đúng với code Java trong zip này — khuyên dùng):
```bash
mysql -u root -p < sql/quanlykythi_full_3nf.sql
```
File này là dump đầy đủ 1 lệnh (schema + dữ liệu gốc + mọi migration, xuất trực tiếp từ
CSDL đã round-trip test 2 lượt ở mục 4.1), đã ở trạng thái CUỐI (cột chuỗi đã xoá).

**Hoặc chạy tuần tự từng bước** (nếu bạn đang có CSDL cũ đã có dữ liệu thật, muốn nâng
cấp dần thay vì cài lại từ đầu — nhớ đúng thứ tự, deploy code Java mới trước bước cuối,
xem mục 4.3):
```bash
mysql -u root -p < sql/hihihi.sql                       # dựng CSDL gốc (bỏ qua nếu đã có)
mysql -u root -p < sql/03_chuan_hoa_3nf.sql              # thêm FK song song + trigger
mysql -u root -p < sql/04_du_lieu_ky_thi_he_2026.sql     # dữ liệu kỳ thi hè đã qua
# --- deploy code Java mới trong zip này trước khi chạy dòng dưới ---
mysql -u root -p < sql/05_drop_cot_chuoi_cu.sql          # xoá cột chuỗi cũ, hoàn tất 3NF
```
