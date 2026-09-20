package com.truong.quanlykythi.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "giang_vien")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class GiangVien {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ma_gv", nullable = false, unique = true, length = 20)
    private String maGv;

    @Column(name = "ho_ten", nullable = false, length = 200)
    private String hoTen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "khoa_id", nullable = false)
    private Khoa khoa;

    // Chuẩn hoá 3NF giai đoạn 2 (docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md): cột
    // chuỗi KHÔNG còn lưu xuống CSDL (chỉ @Transient) - nguồn sự thật duy nhất là
    // monGiangDayChinhRef (khoá ngoại mon_giang_day_chinh_id). BẮT BUỘC khớp đúng 1
    // mon_thi đã tồn tại (xem ChuanHoaResolver.resolveMonThiBatBuoc) - ném
    // IllegalArgumentException nếu không khớp, ngăn dữ liệu sai lặng lẽ lọt vào tính
    // năng loại trừ xung đột lợi ích khi phân công coi thi.
    //
    // QUAN TRỌNG: setMonGiangDayChinh() KHÔNG dùng setter Lombok tự sinh (viết tay bên
    // dưới, Lombok tự bỏ qua sinh trùng) - phải resolve NGAY LÚC gọi setter, không chờ
    // @PreUpdate. Lý do: Hibernate chỉ tính 1 entity là "dirty" (cần UPDATE) khi có Ít
    // NHẤT 1 CỘT MAP THẬT thay đổi giá trị so với lúc load lên; monGiangDayChinh giờ là
    // @Transient nên tự nó đổi giá trị KHÔNG được Hibernate tính là dirty. Nếu chỉ chờ
    // @PreUpdate mới resolve thì gặp đúng bug: sửa giảng viên (form gửi lại y hệt mã GV/
    // họ tên/khoa cũ, chỉ đổi môn giảng dạy) -> Hibernate thấy mã GV/họ tên/khoa không
    // đổi -> tưởng KHÔNG có gì cần lưu -> bỏ qua UPDATE -> @PreUpdate không chạy ->
    // monGiangDayChinhRef không cập nhật -> lưu "thành công" (không lỗi) nhưng dữ liệu
    // thật sự không đổi. Resolve ngay trong setter thì bản thân monGiangDayChinhRef
    // (cột map thật) đổi giá trị ngay lập tức -> Hibernate phát hiện dirty đúng cách.
    @Transient
    private String monGiangDayChinh;

    public void setMonGiangDayChinh(String monGiangDayChinh) {
        this.monGiangDayChinh = monGiangDayChinh;
        this.monGiangDayChinhRef = com.truong.quanlykythi.entity.support.ChuanHoaResolver
                .resolveMonThiBatBuoc(monGiangDayChinh);
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mon_giang_day_chinh_id")
    private MonThi monGiangDayChinhRef;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "nguoi_dung_id")
    private NguoiDung nguoiDung;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Phòng trường hợp entity được dựng qua @Builder (Lombok set field trực tiếp,
        // không qua setter tự viết ở trên) - resolve lại 1 lần nữa cho chắc trước INSERT.
        monGiangDayChinhRef = com.truong.quanlykythi.entity.support.ChuanHoaResolver
                .resolveMonThiBatBuoc(monGiangDayChinh);
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        // Lưới an toàn cuối cùng - bình thường setMonGiangDayChinh() ở trên đã resolve
        // xong từ lúc gọi setter, dòng này chỉ đảm bảo đúng cho trường hợp field bị set
        // trực tiếp (Builder, phản chiếu) bỏ qua setter.
        monGiangDayChinhRef = com.truong.quanlykythi.entity.support.ChuanHoaResolver
                .resolveMonThiBatBuoc(monGiangDayChinh);
    }

    @PostLoad
    protected void onLoad() {
        this.monGiangDayChinh = (this.monGiangDayChinhRef != null) ? this.monGiangDayChinhRef.getTenMon() : null;
    }
}
