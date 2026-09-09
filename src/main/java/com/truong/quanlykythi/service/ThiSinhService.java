package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.ThiSinhDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.LocalDate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ThiSinhService {

    private final ThiSinhRepository thiSinhRepository;
    private final CaThiRepository caThiRepository;
    private final PhongThiRepository phongThiRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final NguoiDungRepository nguoiDungRepository;

    public ThiSinhService(ThiSinhRepository thiSinhRepository,
                          CaThiRepository caThiRepository,
                          PhongThiRepository phongThiRepository,
                          CaThiPhongThiRepository caThiPhongThiRepository,
                          NguoiDungRepository nguoiDungRepository) {
        this.thiSinhRepository = thiSinhRepository;
        this.caThiRepository = caThiRepository;
        this.phongThiRepository = phongThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.nguoiDungRepository = nguoiDungRepository;
    }

    @Transactional(readOnly = true)
    public java.util.List<ThiSinh> findByCaThiId(Long caThiId) {
        return thiSinhRepository.findByCaThiId(caThiId);
    }

    public Page<ThiSinh> findByCaThiId(Long caThiId, Pageable pageable) {
        return thiSinhRepository.findByCaThiId(caThiId, pageable);
    }

    @Transactional(readOnly = true)
    public ThiSinh findById(Long id) {
        return thiSinhRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Thí sinh không tồn tại (id=" + id + ")."));
    }

    /**
     * Thêm thủ công 1 thí sinh vào ca thi.
     * Quy tắc: maSV không được trùng trong cùng 1 CaThi.
     * Nếu phòng thi được chỉ định, phải là phòng đã cấu hình cho CaThi (CaThiPhongThi).
     */
    public ThiSinh them(Long caThiId, ThiSinhDTO dto) {
        CaThi caThi = caThiRepository.findById(caThiId)
                .orElseThrow(() -> new BusinessException("Ca thi không tồn tại."));

        // Kiểm tra trùng maSV trong ca thi
        if (thiSinhRepository.existsByCaThiIdAndMaSv(caThiId, dto.getMaSv())) {
            throw new BusinessException("Mã sinh viên '" + dto.getMaSv() + "' đã tồn tại trong ca thi này.");
        }

        // Truy vấn thông tin sinh viên từ bảng người dùng
        NguoiDung nguoiDung = nguoiDungRepository.findByMaNdAndVaiTro(dto.getMaSv(), NguoiDung.VaiTro.SINH_VIEN)
                .orElseThrow(() -> new BusinessException("Không tìm thấy sinh viên hợp lệ với mã: " + dto.getMaSv()));

        // Kiểm tra phòng thi nếu được chỉ định
        PhongThi phongThi = null;
        if (dto.getPhongThiId() != null) {
            phongThi = phongThiRepository.findById(dto.getPhongThiId())
                    .orElseThrow(() -> new BusinessException("Phòng thi không tồn tại."));
            // Phòng phải thuộc CaThiPhongThi của ca thi này (spec 02-thiet-ke-csdl)
            boolean phongDaCauHinh = caThiPhongThiRepository.existsByCaThiIdAndPhongThiId(caThiId, dto.getPhongThiId());
            if (!phongDaCauHinh) {
                throw new BusinessException("Phòng '" + phongThi.getTenPhong() + "' chưa được cấu hình cho ca thi này. Vui lòng cấu hình phòng trước.");
            }
        }

        ThiSinh thiSinh = new ThiSinh();
        thiSinh.setCaThi(caThi);
        thiSinh.setMaSv(nguoiDung.getMaNd());
        thiSinh.setHoTen(nguoiDung.getHoTen());
        thiSinh.setNgaySinh(nguoiDung.getNgaySinh());
        thiSinh.setLop(nguoiDung.getLop());
        thiSinh.setPhongThi(phongThi);
        thiSinh.setTrangThai(ThiSinh.TrangThaiThiSinh.BINH_THUONG);

        return thiSinhRepository.save(thiSinh);
    }

    /**
     * Sửa thông tin thí sinh.
     * Quy tắc: maSV mới không được trùng với thí sinh khác trong cùng CaThi.
     */
    public ThiSinh sua(Long thiSinhId, ThiSinhDTO dto) {
        ThiSinh thiSinh = findById(thiSinhId);

        // Kiểm tra phòng thi nếu được chỉ định
        PhongThi phongThi = null;
        if (dto.getPhongThiId() != null) {
            phongThi = phongThiRepository.findById(dto.getPhongThiId())
                    .orElseThrow(() -> new BusinessException("Phòng thi không tồn tại."));
            boolean phongDaCauHinh = caThiPhongThiRepository.existsByCaThiIdAndPhongThiId(
                    thiSinh.getCaThi().getId(), dto.getPhongThiId());
            if (!phongDaCauHinh) {
                throw new BusinessException("Phòng '" + phongThi.getTenPhong() + "' chưa được cấu hình cho ca thi này.");
            }
        }

        if (dto.getTrangThai() != null) {
            try {
                thiSinh.setTrangThai(ThiSinh.TrangThaiThiSinh.valueOf(dto.getTrangThai()));
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Trạng thái thí sinh không hợp lệ.");
            }
        }
        if (thiSinh.getTrangThai() == ThiSinh.TrangThaiThiSinh.CAM_THI) {
            thiSinh.setLyDoCamThi(dto.getLyDoCamThi());
        } else {
            thiSinh.setLyDoCamThi(null);
        }

        thiSinh.setPhongThi(phongThi);

        return thiSinhRepository.save(thiSinh);
    }

    /**
     * Xoá thí sinh.
     */
    public void xoa(Long thiSinhId) {
        ThiSinh thiSinh = findById(thiSinhId);
        
        CaThi caThi = thiSinh.getCaThi();
        LocalDate ngayThi = caThi.getKyThiMonThi().getNgayThi();
        LocalTime gioBatDau = caThi.getGioBatDau();
        LocalDateTime thoiGianThi = LocalDateTime.of(ngayThi, gioBatDau);
        
        if (LocalDateTime.now().isAfter(thoiGianThi) || LocalDateTime.now().isEqual(thoiGianThi)) {
            throw new BusinessException("Không thể xoá thí sinh sau khi ca thi đã bắt đầu.");
        }

        thiSinhRepository.delete(thiSinh);
    }
    @Transactional(readOnly = true)
    public Page<ThiSinh> findAll(Pageable pageable) {
        return thiSinhRepository.findAll(pageable);
    }

    /**
     * Xếp phòng tự động — CHỈ trong phạm vi 1 kỳ thi được chọn trước (bắt buộc), tránh
     * xếp nhầm/xếp lẫn thí sinh của các kỳ thi khác nhau vào cùng một đợt xếp phòng.
     */
    public int autoAssignRooms(Long kyThiId) {
        if (kyThiId == null) {
            throw new BusinessException("Vui lòng chọn kỳ thi trước khi xếp phòng tự động.");
        }
        int assignedCount = 0;
        java.util.List<CaThi> allCaThi = caThiRepository.findByKyThiMonThiKyThiId(kyThiId);
        if (allCaThi.isEmpty()) {
            throw new BusinessException("Kỳ thi này chưa có ca thi nào để xếp phòng.");
        }

        for (CaThi caThi : allCaThi) {
            java.util.List<ThiSinh> unassignedStudents = thiSinhRepository.findByCaThiIdAndPhongThiIsNullOrderByHoTenAsc(caThi.getId());
            if (unassignedStudents.isEmpty()) continue;
            
            java.util.List<com.truong.quanlykythi.entity.CaThiPhongThi> roomsForCaThi = caThiPhongThiRepository.findByCaThiId(caThi.getId());
            if (roomsForCaThi.isEmpty()) continue;
            
            int studentIdx = 0;
            
            for (com.truong.quanlykythi.entity.CaThiPhongThi ctpt : roomsForCaThi) {
                if (studentIdx >= unassignedStudents.size()) break;
                
                PhongThi phong = ctpt.getPhongThi();
                long currentAssigned = thiSinhRepository.countByCaThiIdAndPhongThiId(caThi.getId(), phong.getId());
                long availableCapacity = phong.getSucChua() - currentAssigned;
                
                while (availableCapacity > 0 && studentIdx < unassignedStudents.size()) {
                    ThiSinh student = unassignedStudents.get(studentIdx);
                    student.setPhongThi(phong);
                    thiSinhRepository.save(student);
                    
                    assignedCount++;
                    studentIdx++;
                    availableCapacity--;
                }
            }
        }
        
        return assignedCount;
    }

    // =====================================================================
    // Thêm thí sinh thủ công (không cần tài khoản người dùng có sẵn) — cho phép
    // chọn nhiều môn thi/ca thi cùng lúc cho 1 thí sinh, miễn không trùng giờ.
    // =====================================================================
    @Transactional
    public java.util.List<ThiSinh> themThuCongNhieuCaThi(com.truong.quanlykythi.dto.ThiSinhManualAddDTO dto) {
        if (dto.getCaThiIds() == null || dto.getCaThiIds().isEmpty()) {
            throw new BusinessException("Vui lòng chọn ít nhất 1 môn thi/ca thi cho thí sinh.");
        }
        String maSv = dto.getMaSv() == null ? null : dto.getMaSv().trim();
        if (maSv == null || maSv.isEmpty()) {
            throw new BusinessException("Mã sinh viên không được để trống.");
        }

        // Nạp các ca thi được chọn (loại trùng id nếu người dùng chọn lặp)
        java.util.LinkedHashSet<Long> caThiIdSet = new java.util.LinkedHashSet<>(dto.getCaThiIds());
        java.util.List<CaThi> caThiDuocChon = new java.util.ArrayList<>();
        for (Long caThiId : caThiIdSet) {
            CaThi caThi = caThiRepository.findById(caThiId)
                    .orElseThrow(() -> new BusinessException("Ca thi không tồn tại (id=" + caThiId + ")."));
            if (thiSinhRepository.existsByCaThiIdAndMaSv(caThiId, maSv)) {
                throw new BusinessException("Sinh viên '" + maSv + "' đã có trong ca thi này rồi.");
            }
            caThiDuocChon.add(caThi);
        }

        // Lấy toàn bộ ca thi mà sinh viên này ĐÃ đăng ký ở các lượt trước, để kiểm tra
        // trùng giờ chéo với các lượt cũ, không chỉ trong các lượt đang chọn.
        java.util.List<ThiSinh> daDangKyTruocDo = thiSinhRepository.findByMaSvOrderByCaThiIdDesc(maSv);
        java.util.List<CaThi> tatCaCaThiCanKiemTra = new java.util.ArrayList<>(caThiDuocChon);
        for (ThiSinh ts : daDangKyTruocDo) {
            tatCaCaThiCanKiemTra.add(ts.getCaThi());
        }

        // Kiểm tra trùng giờ theo cặp (cùng ngày thi, khoảng giờ giao nhau)
        for (int i = 0; i < tatCaCaThiCanKiemTra.size(); i++) {
            for (int j = i + 1; j < tatCaCaThiCanKiemTra.size(); j++) {
                CaThi a = tatCaCaThiCanKiemTra.get(i);
                CaThi b = tatCaCaThiCanKiemTra.get(j);
                if (a.getId().equals(b.getId())) continue;
                if (biTrungGio(a, b)) {
                    String tenMonA = a.getKyThiMonThi() != null && a.getKyThiMonThi().getMonThi() != null
                            ? a.getKyThiMonThi().getMonThi().getTenMon() : ("ca thi #" + a.getId());
                    String tenMonB = b.getKyThiMonThi() != null && b.getKyThiMonThi().getMonThi() != null
                            ? b.getKyThiMonThi().getMonThi().getTenMon() : ("ca thi #" + b.getId());
                    throw new BusinessException("Không thể đăng ký: môn '" + tenMonA + "' và môn '" + tenMonB
                            + "' bị trùng ca thi (cùng ngày, giao giờ thi) cho sinh viên " + maSv + ".");
                }
            }
        }

        java.util.List<ThiSinh> daTao = new java.util.ArrayList<>();
        for (CaThi caThi : caThiDuocChon) {
            ThiSinh thiSinh = new ThiSinh();
            thiSinh.setCaThi(caThi);
            thiSinh.setMaSv(maSv);
            thiSinh.setHoTen(dto.getHoTen());
            thiSinh.setNgaySinh(dto.getNgaySinh());
            thiSinh.setLop(dto.getLop());
            thiSinh.setTrangThai(ThiSinh.TrangThaiThiSinh.BINH_THUONG);
            daTao.add(thiSinhRepository.save(thiSinh));
        }
        return daTao;
    }

    private boolean biTrungGio(CaThi a, CaThi b) {
        if (a.getKyThiMonThi() == null || b.getKyThiMonThi() == null) return false;
        LocalDate ngayA = a.getKyThiMonThi().getNgayThi();
        LocalDate ngayB = b.getKyThiMonThi().getNgayThi();
        if (ngayA == null || ngayB == null || !ngayA.equals(ngayB)) return false;
        LocalTime batDauA = a.getGioBatDau();
        LocalTime ketThucA = a.getGioKetThuc();
        LocalTime batDauB = b.getGioBatDau();
        LocalTime ketThucB = b.getGioKetThuc();
        if (batDauA == null || ketThucA == null || batDauB == null || ketThucB == null) return false;
        return batDauA.isBefore(ketThucB) && batDauB.isBefore(ketThucA);
    }

    // =====================================================================
    // Khi kỳ thi kết thúc: trả trạng thái xếp phòng của toàn bộ thí sinh thuộc kỳ thi
    // đó về "chưa xếp" (không xoá lịch sử môn thi/ca thi đã đăng ký).
    // =====================================================================
    @Transactional
    public int xoaXepPhongTheoKyThi(Long kyThiId) {
        java.util.List<ThiSinh> danhSach = thiSinhRepository.findByCaThi_KyThiMonThi_KyThi_Id(kyThiId);
        int count = 0;
        for (ThiSinh ts : danhSach) {
            if (ts.getPhongThi() != null || ts.getSoThuTuPhong() != null) {
                ts.setPhongThi(null);
                ts.setSoThuTuPhong(null);
                thiSinhRepository.save(ts);
                count++;
            }
        }
        return count;
    }

    // =====================================================================
    // Chi tiết thí sinh: thông tin hiện tại + lịch sử thi các kỳ trước (theo mã SV).
    // =====================================================================
    @Transactional(readOnly = true)
    public java.util.List<ThiSinh> findLichSuTheoMaSv(String maSv) {
        return thiSinhRepository.findByMaSvOrderByCaThiIdDesc(maSv);
    }

    // =====================================================================
    // Lịch sử thi theo kỳ thi: toàn bộ thí sinh đã dự thi trong 1 kỳ thi được chọn.
    // =====================================================================
    @Transactional(readOnly = true)
    public Page<ThiSinh> findByKyThiId(Long kyThiId, Pageable pageable) {
        return thiSinhRepository.findByCaThi_KyThiMonThi_KyThi_IdOrderByHoTenAsc(kyThiId, pageable);
    }
}
