package com.truong.quanlykythi.entity.support;

import com.truong.quanlykythi.entity.Lop;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.LopRepository;
import com.truong.quanlykythi.repository.MonThiRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

/**
 * Chuẩn hoá 3NF giai đoạn 2 (xem docs/05-chuan-hoa-3nf-va-du-lieu-ky-thi-cu.md).
 *
 * Entity JPA (ThiSinh, NguoiDung, GiangVien) KHÔNG được Spring quản lý vòng đời
 * (được `new` trực tiếp / Hibernate tự khởi tạo) nên không @Autowired được repository
 * vào entity. Đây là cách chuẩn để 1 entity vẫn gọi được tới tầng dữ liệu trong
 * @PrePersist/@PreUpdate: 1 Spring bean duy nhất, khởi tạo lúc ứng dụng start, gán
 * repository vào biến static để entity gọi qua phương thức static.
 *
 * Mục đích: cho phép ThiSinh.getLop()/setLop(String), NguoiDung.getLop()/setLop(String),
 * GiangVien.getMonGiangDayChinh()/setMonGiangDayChinh(String) GIỮ NGUYÊN chữ ký kiểu
 * String như trước (để ~30 file Service/DTO/Controller/Thymeleaf hiện có không cần sửa
 * 1 dòng nào), trong khi dữ liệu thật sự lưu xuống CSDL chỉ còn qua khoá ngoại
 * (lop_id / mon_giang_day_chinh_id) — không còn cột chuỗi vật lý nào bị trùng lặp.
 */
@Component
public class ChuanHoaResolver {

    private static LopRepository lopRepository;
    private static MonThiRepository monThiRepository;
    private static KhoaRepository khoaRepository;

    public ChuanHoaResolver(LopRepository lopRepository, MonThiRepository monThiRepository,
                             KhoaRepository khoaRepository) {
        ChuanHoaResolver.lopRepository = lopRepository;
        ChuanHoaResolver.monThiRepository = monThiRepository;
        ChuanHoaResolver.khoaRepository = khoaRepository;
    }

    @PostConstruct
    void kiemTraDaKhoiTao() {
        // Chỉ để phát hiện sớm nếu Spring không khởi tạo bean này (sẽ NPE ở
        // resolveOrCreateLop/resolveMonThiBatBuoc thay vì lỗi khó hiểu ở nơi khác).
        if (lopRepository == null || monThiRepository == null || khoaRepository == null) {
            throw new IllegalStateException("ChuanHoaResolver chưa được Spring khởi tạo đúng cách");
        }
    }

    /**
     * Dùng cho ThiSinh.lop: nếu tên lớp chưa có trong danh mục `lop` (đúng khoa) thì
     * TỰ TẠO mới - giữ đúng tinh thần "danh mục gợi ý" đã ghi trong Lop.java, không
     * chặn luồng Excel import khi gặp tên lớp mới phát sinh. khoaId=null -> trả về null
     * (không đủ căn cứ xác định lớp thuộc khoa nào, giữ hành vi cũ của dữ liệu thí sinh
     * cũ trước đợt mở rộng - xem comment ở ThiSinh.khoa).
     */
    public static Lop resolveOrCreateLop(String tenLop, Long khoaId) {
        if (tenLop == null || tenLop.isBlank() || khoaId == null) {
            return null;
        }
        return lopRepository.findByKhoaIdAndTenLop(khoaId, tenLop)
                .orElseGet(() -> {
                    Lop moi = new Lop();
                    moi.setTenLop(tenLop);
                    moi.setKhoa(khoaRepository.getReferenceById(khoaId));
                    return lopRepository.save(moi);
                });
    }

    /**
     * Dùng cho NguoiDung.lop: KHÔNG tự tạo lớp mới (khoaId ở nguoi_dung không đáng tin
     * cậy - chỉ có ý nghĩa cho vai_tro=QUAN_LY, xem comment ở NguoiDung.khoa), chỉ tra
     * cứu danh mục đã có.
     */
    public static Lop resolveLopKhongTuTao(String tenLop, Long khoaId) {
        if (tenLop == null || tenLop.isBlank()) {
            return null;
        }
        if (khoaId != null) {
            return lopRepository.findByKhoaIdAndTenLop(khoaId, tenLop)
                    .orElseGet(() -> lopRepository.findFirstByTenLop(tenLop).orElse(null));
        }
        return lopRepository.findFirstByTenLop(tenLop).orElse(null);
    }

    /**
     * Dùng cho GiangVien.monGiangDayChinh: BẮT BUỘC phải khớp đúng 1 mon_thi đã tồn
     * tại (không tự tạo) - đây là danh mục môn thi được kiểm soát chặt, dùng để loại
     * trừ xung đột lợi ích khi phân công coi thi, sai lệch ở đây nguy hiểm hơn nhiều so
     * với sai lệch tên lớp.
     */
    public static MonThi resolveMonThiBatBuoc(String tenMon) {
        if (tenMon == null || tenMon.isBlank()) {
            throw new IllegalArgumentException("mon_giang_day_chinh không được để trống");
        }
        return monThiRepository.findByTenMon(tenMon)
                .orElseThrow(() -> new IllegalArgumentException(
                        "mon_giang_day_chinh phải khớp đúng tên 1 môn thi đã có trong bảng mon_thi: \"" + tenMon + "\""));
    }
}
