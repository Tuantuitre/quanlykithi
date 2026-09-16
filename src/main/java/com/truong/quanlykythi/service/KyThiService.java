package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.KyThiDTO;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.KyThiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class KyThiService {

    private final KyThiRepository kyThiRepository;
    private final ThiSinhService thiSinhService;

    // Thứ tự hiển thị chuẩn cho toàn hệ thống: kỳ thi có năm/ngày bắt đầu gần nhất
    // (mới nhất) lên đầu trang, giảm dần theo năm. id giảm dần dùng làm tiêu chí phụ
    // để ổn định thứ tự giữa các kỳ thi có cùng ngày bắt đầu.
    private static final Sort SAP_XEP_MAC_DINH = Sort.by(
            Sort.Order.desc("ngayBatDau"),
            Sort.Order.desc("id"));

    private static final DateTimeFormatter DINH_DANG_NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public KyThiService(KyThiRepository kyThiRepository, ThiSinhService thiSinhService) {
        this.kyThiRepository = kyThiRepository;
        this.thiSinhService = thiSinhService;
    }

    private Pageable apSapXepMacDinh(Pageable pageable) {
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), SAP_XEP_MAC_DINH);
    }

    public Page<KyThi> findAll(Pageable pageable) {
        return kyThiRepository.findAll(apSapXepMacDinh(pageable));
    }
    
    public Page<KyThi> search(String keyword, Pageable pageable) {
        Pageable sorted = apSapXepMacDinh(pageable);
        if (keyword == null || keyword.trim().isEmpty()) {
            return kyThiRepository.findAll(sorted);
        }
        return kyThiRepository.findByTenKyThiContainingIgnoreCase(keyword.trim(), sorted);
    }

    /**
     * Danh sách đầy đủ (không phân trang), đã sắp xếp theo năm giảm dần — dùng cho
     * các màn hình cần chọn kỳ thi từ danh sách (dropdown chọn kỳ thi...).
     */
    @Transactional(readOnly = true)
    public List<KyThi> findAllSapXep() {
        return kyThiRepository.findAll(SAP_XEP_MAC_DINH);
    }

    public KyThi findById(Long id) {
        return kyThiRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Không tìm thấy kỳ thi với ID: " + id));
    }

    // ===================== Lọc 3 tầng cho màn Phân công giám thị =====================
    @Transactional(readOnly = true)
    public List<String> findDistinctNamHoc() {
        return kyThiRepository.findDistinctNamHoc();
    }

    @Transactional(readOnly = true)
    public List<KyThi> findByNamHoc(String namHoc) {
        return kyThiRepository.findByNamHocOrderByNgayBatDauDesc(namHoc);
    }

    @Transactional(readOnly = true)
    public List<KyThi> findByNamHocAndHocKy(String namHoc, KyThi.HocKy hocKy) {
        return kyThiRepository.findByNamHocAndHocKyOrderByNgayBatDauDesc(namHoc, hocKy);
    }

    @Transactional(readOnly = true)
    public List<KyThi> findByNamHocAndHocKyAndDot(String namHoc, KyThi.HocKy hocKy, KyThi.Dot dot) {
        return kyThiRepository.findByNamHocAndHocKyAndDotOrderByNgayBatDauDesc(namHoc, hocKy, dot);
    }

    public void save(KyThiDTO dto) {
        KyThi kyThi;
        KyThi.TrangThai trangThaiTruocKhiLuu = null;
        if (dto.getId() != null) {
            kyThi = findById(dto.getId());
            trangThaiTruocKhiLuu = kyThi.getTrangThai();
        } else {
            kyThi = new KyThi();
        }

        KyThi.TrangThai trangThaiMoi = dto.getTrangThai() != null ? dto.getTrangThai() : KyThi.TrangThai.NHAP;
        kiemTraChuyenTrangThaiHopLe(trangThaiMoi, dto.getNgayBatDau(), dto.getNgayKetThuc());

        kyThi.setTenKyThi(dto.getTenKyThi());
        kyThi.setNgayBatDau(dto.getNgayBatDau());
        kyThi.setNgayKetThuc(dto.getNgayKetThuc());
        kyThi.setMoTa(dto.getMoTa());
        kyThi.setTrangThai(trangThaiMoi);
        kyThi.setNamHoc(dto.getNamHoc());
        kyThi.setHocKy(dto.getHocKy());
        kyThi.setLoaiKyThi(dto.getLoaiKyThi());
        kyThi.setDot(dto.getDot());

        kyThiRepository.save(kyThi);

        // Khi kỳ thi chuyển sang "Đã kết thúc": tự động dọn trạng thái xếp phòng của
        // toàn bộ thí sinh thuộc kỳ thi này (trả phòng về "chưa xếp") để phòng thi được
        // giải phóng cho các kỳ thi sau. Lịch sử thi (môn thi/ca thi đã đăng ký) được
        // giữ nguyên để còn tra cứu ở màn "Lịch sử thi".
        boolean vuaChuyenSangKetThuc = kyThi.getTrangThai() == KyThi.TrangThai.DA_KET_THUC
                && trangThaiTruocKhiLuu != KyThi.TrangThai.DA_KET_THUC;
        if (vuaChuyenSangKetThuc) {
            thiSinhService.xoaXepPhongTheoKyThi(kyThi.getId());
        }
    }

    public void deleteById(Long id) {
        kyThiRepository.deleteById(id);
    }

    /**
     * Chặn Admin ép trạng thái kỳ thi lệch với mốc thời gian thực tế. Áp dụng cho
     * MỌI lần lưu (tạo mới lẫn chỉnh sửa) vì cột trangThai là giá trị Admin chọn
     * thủ công trên form — không tự bị hệ thống ghi đè.
     * <p>
     * Lưu ý quan trọng: {@code KyThi.getTrangThaiThucTe()} (dùng để HIỂN THỊ)
     * chỉ tự suy ra trạng thái theo ngày khi giá trị lưu trong CSDL đang là
     * NHAP/DANG_TO_CHUC; còn DA_KET_THUC thì luôn giữ nguyên, KHÔNG bị ghi đè.
     * Nghĩa là nếu không chặn ở đây, Admin có thể ép trạng thái đi ngược với thời
     * gian thực tế theo CẢ HAI CHIỀU:
     * <ul>
     *   <li>Kết thúc sớm khi kỳ thi thực chất chưa diễn ra xong (chiều "tiến"),
     *   kéo theo việc tự động thu hồi phòng thi của toàn bộ thí sinh ngay lập tức
     *   (xem nhánh {@code vuaChuyenSangKetThuc} bên trên).</li>
     *   <li><b>Hoặc lùi một kỳ thi thực chất ĐÃ KẾT THÚC (đã qua ngày kết thúc)
     *   về lại "Đang tổ chức"/"Nháp" (chiều "lùi")</b> — dữ liệu này không được
     *   {@code getTrangThaiThucTe()} sửa lại vì đang lưu là NHAP/DANG_TO_CHUC nên
     *   được coi là hợp lệ, khiến các nơi đọc trực tiếp cột trangThai thô (ví dụ
     *   {@code HomeController} đếm kỳ thi cho trang chủ) hiển thị sai là kỳ thi đó
     *   "đang tổ chức"/"nháp" dù thực tế đã kết thúc từ lâu.</li>
     * </ul>
     *
     * <ul>
     *   <li><b>NHAP</b> (Nháp): không được chọn nếu kỳ thi đã qua ngày kết thúc
     *   (hôm nay > ngày kết thúc) — không thể lùi một kỳ thi đã kết thúc về Nháp.</li>
     *   <li><b>DANG_TO_CHUC</b> (Đang tổ chức): chỉ được chọn kể từ ngày 01 của
     *   tháng chứa ngày bắt đầu (VD: ngày bắt đầu 15/10 -> được mở sớm nhất từ
     *   ngày 01/10) VÀ chưa qua ngày kết thúc kỳ thi — chưa tới ngày mở hoặc đã
     *   qua ngày kết thúc thì đều không cho chuyển sang trạng thái này.</li>
     *   <li><b>DA_KET_THUC</b> (Đã kết thúc): chỉ được chọn khi hôm nay đã qua
     *   ngày kết thúc kỳ thi (hôm nay > ngày kết thúc), chưa tới/chưa qua ngày
     *   kết thúc thì chưa cho kết thúc.</li>
     * </ul>
     *
     * @throws BusinessException nếu thao tác chuyển trạng thái chưa hợp lệ theo
     *                            thời gian hiện tại.
     */
    private void kiemTraChuyenTrangThaiHopLe(KyThi.TrangThai trangThaiMoi, LocalDate ngayBatDau, LocalDate ngayKetThuc) {
        if (trangThaiMoi == null || ngayBatDau == null || ngayKetThuc == null) {
            return;
        }
        LocalDate homNay = LocalDate.now();
        boolean daQuaNgayKetThuc = homNay.isAfter(ngayKetThuc);

        if (trangThaiMoi == KyThi.TrangThai.NHAP && daQuaNgayKetThuc) {
            throw new BusinessException("Chưa thể chuyển trạng thái sang \"Nháp\": kỳ thi đã qua ngày kết thúc ("
                    + ngayKetThuc.format(DINH_DANG_NGAY) + ") nên không thể lùi về trạng thái \"Nháp\" nữa. "
                    + "Hôm nay là " + homNay.format(DINH_DANG_NGAY) + ".");
        }

        if (trangThaiMoi == KyThi.TrangThai.DANG_TO_CHUC) {
            LocalDate ngayDuocMoSom = ngayBatDau.withDayOfMonth(1);
            if (homNay.isBefore(ngayDuocMoSom)) {
                throw new BusinessException("Chưa thể chuyển trạng thái sang \"Đang tổ chức\": kỳ thi bắt đầu ngày "
                        + ngayBatDau.format(DINH_DANG_NGAY) + " nên chỉ được mở sớm nhất từ ngày "
                        + ngayDuocMoSom.format(DINH_DANG_NGAY) + " (ngày 01 của tháng có ngày bắt đầu). "
                        + "Hôm nay là " + homNay.format(DINH_DANG_NGAY) + ".");
            }
            if (daQuaNgayKetThuc) {
                throw new BusinessException("Chưa thể chuyển trạng thái sang \"Đang tổ chức\": kỳ thi đã qua ngày kết thúc ("
                        + ngayKetThuc.format(DINH_DANG_NGAY) + ") nên không thể lùi về trạng thái \"Đang tổ chức\" nữa. "
                        + "Hôm nay là " + homNay.format(DINH_DANG_NGAY) + ".");
            }
        }

        if (trangThaiMoi == KyThi.TrangThai.DA_KET_THUC && !daQuaNgayKetThuc) {
            throw new BusinessException("Chưa thể chuyển trạng thái sang \"Đã kết thúc\": phải sau ngày kết thúc kỳ thi ("
                    + ngayKetThuc.format(DINH_DANG_NGAY) + ") mới được phép kết thúc. "
                    + "Hôm nay là " + homNay.format(DINH_DANG_NGAY) + ".");
        }
    }
}