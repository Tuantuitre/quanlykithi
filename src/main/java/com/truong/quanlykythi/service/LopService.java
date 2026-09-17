package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.LopDTO;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.Lop;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.LopRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

/**
 * Quản lý Lớp — mỗi Lớp thuộc về đúng 1 Khoa. Dùng làm danh mục cho ô chọn "Lớp" khi
 * khai báo thí sinh (thay vì gõ tự do).
 */
@Service
@Transactional
public class LopService {

    private final LopRepository lopRepository;
    private final KhoaRepository khoaRepository;
    private final ThiSinhRepository thiSinhRepository;

    public LopService(LopRepository lopRepository, KhoaRepository khoaRepository,
                       ThiSinhRepository thiSinhRepository) {
        this.lopRepository = lopRepository;
        this.khoaRepository = khoaRepository;
        this.thiSinhRepository = thiSinhRepository;
    }

    /** Toàn bộ lớp, sắp theo Tên khoa rồi Tên lớp — dùng để đổ dữ liệu cho ô chọn Lớp
     *  (JS lọc theo Khoa được chọn) ở màn Quản lý thí sinh. */
    @Transactional(readOnly = true)
    public List<Lop> findAll() {
        List<Lop> all = lopRepository.findAll();
        all.sort(Comparator
                .comparing((Lop l) -> l.getKhoa() != null ? l.getKhoa().getTenKhoa() : "",
                        String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Lop::getTenLop, String.CASE_INSENSITIVE_ORDER));
        return all;
    }

    @Transactional(readOnly = true)
    public List<Lop> findByKhoaId(Long khoaId) {
        return lopRepository.findByKhoaIdOrderByTenLopAsc(khoaId);
    }

    @Transactional(readOnly = true)
    public long demSoLopTheoKhoa(Long khoaId) {
        return lopRepository.countByKhoaId(khoaId);
    }

    @Transactional(readOnly = true)
    public Lop findById(Long id) {
        return lopRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Lớp không tồn tại (id=" + id + ")."));
    }

    public Lop save(LopDTO dto) {
        if (dto.getKhoaId() == null) {
            throw new BusinessException("Vui lòng chọn khoa cho lớp.");
        }
        Khoa khoa = khoaRepository.findById(dto.getKhoaId())
                .orElseThrow(() -> new BusinessException("Khoa không tồn tại."));

        String tenLop = dto.getTenLop() == null ? null : dto.getTenLop().trim();

        Lop lop;
        if (dto.getId() != null) {
            lop = findById(dto.getId());
            if (lopRepository.existsByKhoaIdAndTenLopIgnoreCaseAndIdNot(khoa.getId(), tenLop, dto.getId())) {
                throw new BusinessException("Lớp '" + tenLop + "' đã tồn tại trong khoa '" + khoa.getTenKhoa() + "'.");
            }
        } else {
            lop = new Lop();
            if (lopRepository.existsByKhoaIdAndTenLopIgnoreCase(khoa.getId(), tenLop)) {
                throw new BusinessException("Lớp '" + tenLop + "' đã tồn tại trong khoa '" + khoa.getTenKhoa() + "'.");
            }
        }
        lop.setKhoa(khoa);
        lop.setTenLop(tenLop);
        return lopRepository.save(lop);
    }

    /**
     * Chặn xoá nếu còn thí sinh đang gán tên lớp này (so khớp theo tên, vì ThiSinh.lop
     * vẫn là cột chuỗi tự do — xem ghi chú ở {@link Lop}).
     */
    public void deleteById(Long id) {
        Lop lop = findById(id);
        long soThiSinh = thiSinhRepository.countByLop(lop.getTenLop());
        if (soThiSinh > 0) {
            throw new BusinessException("Không thể xoá lớp '" + lop.getTenLop() + "' vì còn " + soThiSinh
                    + " thí sinh đang thuộc lớp này.");
        }
        lopRepository.delete(lop);
    }
}
