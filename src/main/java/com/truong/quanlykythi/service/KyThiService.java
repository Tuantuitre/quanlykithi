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

    public void save(KyThiDTO dto) {
        KyThi kyThi;
        KyThi.TrangThai trangThaiTruocKhiLuu = null;
        if (dto.getId() != null) {
            kyThi = findById(dto.getId());
            trangThaiTruocKhiLuu = kyThi.getTrangThai();
        } else {
            kyThi = new KyThi();
        }

        kyThi.setTenKyThi(dto.getTenKyThi());
        kyThi.setNgayBatDau(dto.getNgayBatDau());
        kyThi.setNgayKetThuc(dto.getNgayKetThuc());
        kyThi.setMoTa(dto.getMoTa());
        kyThi.setTrangThai(dto.getTrangThai() != null ? dto.getTrangThai() : KyThi.TrangThai.NHAP);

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
}