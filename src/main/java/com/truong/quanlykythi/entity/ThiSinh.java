package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "thi_sinh")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ThiSinh {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_sv", nullable = false, length = 20)
    private String maSv;

    @Column(name = "ho_ten", nullable = false, length = 200)
    private String hoTen;

    @Column(name = "ngay_sinh")
    private LocalDate ngaySinh;

    // Chuẩn hoá 3NF giai đoạn 2 (docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md): cột
    // "lop" chuỗi KHÔNG còn lưu xuống CSDL (chỉ @Transient) - nguồn sự thật duy nhất là
    // lopRef (khoá ngoại lop_id). getLop()/setLop(String) giữ nguyên chữ ký String như
    // cột cũ, nên ExcelImportService, ThiSinhService, ThiSinhDTO, 8 template hiển thị
    // ts.lop... không cần sửa gì.
    //
    // QUAN TRỌNG: setLop()/setKhoa() KHÔNG dùng setter Lombok tự sinh (viết tay bên
    // dưới) - phải đồng bộ lopRef NGAY LÚC gọi setter, không chỉ chờ @PreUpdate. Lý do:
    // Hibernate chỉ tính entity "dirty" (cần UPDATE) khi có ÍT NHẤT 1 CỘT MAP THẬT đổi
    // giá trị so với lúc load lên; lop giờ @Transient nên tự đổi KHÔNG được Hibernate
    // tính là dirty. Nếu chỉ chờ @PreUpdate resolve thì gặp bug: sửa thí sinh (form gửi
    // lại y hệt mã SV/họ tên cũ, chỉ đổi lớp) -> Hibernate thấy các cột khác không đổi
    // -> tưởng không có gì cần lưu -> bỏ qua UPDATE -> lopRef không cập nhật -> lưu
    // "thành công" nhưng dữ liệu thật không đổi. Đồng bộ ngay trong setter thì lopRef
    // (cột map thật) đổi giá trị ngay lập tức -> Hibernate phát hiện dirty đúng cách.
    // setLop() gọi trước hay setKhoa() gọi trước đều không sao - lần gọi SAU CÙNG luôn
    // tính lại đúng bằng giá trị lop/khoa hiện có tại thời điểm đó.
    @Transient
    private String lop;

    public void setLop(String lop) {
        this.lop = lop;
        dongBoLopRef();
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lop_id")
    private Lop lopRef;

    // lopNhapTay: CHỈ có giá trị khi lopRef không resolve được (chưa biết Khoa hoặc tên
    // lớp không khớp danh mục) - đây KHÔNG phải dữ liệu trùng lặp với lopRef.tenLop (khi
    // lopRef có giá trị, cột này luôn NULL) nên không vi phạm 3NF, chỉ là nơi giữ tạm
    // "chuỗi gốc đã nhập" để không mất dữ liệu. Bắt buộc phải có: ExcelImportService ghi
    // rõ trong comment là cột Khoa lúc import "để trống hoặc không khớp thì bỏ qua,
    // KHÔNG chặn import" - tức đây là luồng THẬT SỰ xảy ra thường xuyên, không phải case
    // hiếm, nên không thể bỏ qua như bản vá trước.
    @Column(name = "lop_nhap_tay", length = 50)
    private String lopNhapTay;

    // Nullable: dữ liệu thí sinh cũ (trước đợt mở rộng) không đủ căn cứ suy ra Khoa/Khóa
    // học chính xác nên để trống; bắt buộc nhập ở tầng ứng dụng cho thí sinh mới (Service).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoa_id")
    private Khoa khoa;

    public void setKhoa(Khoa khoa) {
        this.khoa = khoa;
        dongBoLopRef();
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoa_hoc_id")
    private KhoaHoc khoaHoc;

    @Column(name = "sbd", length = 20)
    private String sbd;

    @Column(name = "so_thu_tu_phong")
    private Integer soThuTuPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ca_thi_id", nullable = false)
    private CaThi caThi;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "phong_thi_id")
    private PhongThi phongThi;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiThiSinh trangThai = TrangThaiThiSinh.BINH_THUONG;

    @Column(name = "ly_do_cam_thi")
    private String lyDoCamThi;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Lưới an toàn - bình thường setLop()/setKhoa() ở trên đã đồng bộ xong từ lúc
        // gọi setter; dòng này chỉ đảm bảo đúng cho trường hợp field bị set trực tiếp
        // (Builder, phản chiếu) bỏ qua setter.
        dongBoLopRef();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        dongBoLopRef();
    }

    @PostLoad
    protected void onLoad() {
        this.lop = (this.lopRef != null) ? this.lopRef.getTenLop() : this.lopNhapTay;
    }

    private void dongBoLopRef() {
        Long khoaId = (this.khoa != null) ? this.khoa.getId() : null;
        this.lopRef = com.truong.quanlykythi.entity.support.ChuanHoaResolver.resolveOrCreateLop(this.lop, khoaId);
        // Resolve được -> lopRef.tenLop đã là nguồn sự thật, không cần giữ bản nháp nữa.
        // Resolve KHÔNG được (chưa biết Khoa / tên lớp không khớp danh mục) -> giữ lại
        // đúng chuỗi đã nhập ở lopNhapTay để không mất dữ liệu (xem comment ở field).
        this.lopNhapTay = (this.lopRef == null) ? this.lop : null;
    }

    public enum TrangThaiThiSinh {
        BINH_THUONG, CAM_THI
    }
}
