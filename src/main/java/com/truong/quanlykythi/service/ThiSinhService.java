package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.ThiSinhDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.Khoa;
import com.truong.quanlykythi.entity.KhoaHoc;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.KhoaHocRepository;
import com.truong.quanlykythi.repository.KhoaRepository;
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
    private final KhoaRepository khoaRepository;
    private final KhoaHocRepository khoaHocRepository;
    private final CaThiService caThiService;

    public ThiSinhService(ThiSinhRepository thiSinhRepository,
                          CaThiRepository caThiRepository,
                          PhongThiRepository phongThiRepository,
                          CaThiPhongThiRepository caThiPhongThiRepository,
                          NguoiDungRepository nguoiDungRepository,
                          KhoaRepository khoaRepository,
                          KhoaHocRepository khoaHocRepository,
                          CaThiService caThiService) {
        this.thiSinhRepository = thiSinhRepository;
        this.caThiRepository = caThiRepository;
        this.phongThiRepository = phongThiRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.nguoiDungRepository = nguoiDungRepository;
        this.khoaRepository = khoaRepository;
        this.khoaHocRepository = khoaHocRepository;
        this.caThiService = caThiService;
    }

    private Khoa timKhoaTheoId(Long khoaId) {
        if (khoaId == null) return null;
        return khoaRepository.findById(khoaId)
                .orElseThrow(() -> new BusinessException("Khoa không tồn tại."));
    }

    private KhoaHoc timKhoaHocTheoId(Long khoaHocId) {
        if (khoaHocId == null) return null;
        return khoaHocRepository.findById(khoaHocId)
                .orElseThrow(() -> new BusinessException("Khóa học không tồn tại."));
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

        if (caThi.isDaKetThucTheoThoiGian()) {
            throw new BusinessException("Ca thi này đã kết thúc (quá khứ), không thể thêm thí sinh mới.");
        }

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
            long daXep = thiSinhRepository.countByCaThiIdAndPhongThiId(caThiId, phongThi.getId());
            if (daXep >= phongThi.getSucChua()) {
                throw new BusinessException("Phòng '" + phongThi.getTenPhong() + "' đã đủ sức chứa ("
                    + daXep + "/" + phongThi.getSucChua() + "), vui lòng chọn phòng khác.");
            }
        }

        java.util.List<ThiSinh> daDangKyTruocDo = thiSinhRepository.findByMaSvOrderByCaThiIdDesc(dto.getMaSv());
        java.util.List<CaThi> canKiemTra = new java.util.ArrayList<>();
        canKiemTra.add(caThi);
        for (ThiSinh ts : daDangKyTruocDo) { canKiemTra.add(ts.getCaThi()); }
        kiemTraTrungGio(canKiemTra);

        ThiSinh thiSinh = new ThiSinh();
        thiSinh.setCaThi(caThi);
        thiSinh.setMaSv(nguoiDung.getMaNd());
        thiSinh.setHoTen(nguoiDung.getHoTen());
        thiSinh.setNgaySinh(nguoiDung.getNgaySinh());
        thiSinh.setLop(nguoiDung.getLop());
        thiSinh.setKhoa(timKhoaTheoId(dto.getKhoaId()));
        thiSinh.setKhoaHoc(timKhoaHocTheoId(dto.getKhoaHocId()));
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

        if (thiSinh.getCaThi() != null && thiSinh.getCaThi().isDaKetThucTheoThoiGian()) {
            throw new BusinessException("Ca thi này đã kết thúc (quá khứ), không thể chỉnh sửa thí sinh.");
        }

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
            long daXep = thiSinhRepository.countByCaThiIdAndPhongThiIdAndIdNot(
                    thiSinh.getCaThi().getId(), dto.getPhongThiId(), thiSinhId);
            if (daXep >= phongThi.getSucChua()) {
                throw new BusinessException("Phòng '" + phongThi.getTenPhong() + "' đã đủ sức chứa ("
                    + daXep + "/" + phongThi.getSucChua() + "), vui lòng chọn phòng khác.");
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
        thiSinh.setKhoa(timKhoaTheoId(dto.getKhoaId()));
        thiSinh.setKhoaHoc(timKhoaHocTheoId(dto.getKhoaHocId()));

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
     * Danh sách dùng cho màn "Quản lý Tất cả Thí sinh": chỉ những lượt đăng ký thuộc
     * ca thi HIỆN TẠI / SẮP TỚI (chưa đóng) — không bao giờ hiển thị các lượt đăng ký
     * thuộc ca thi đã trôi qua (đã đóng). Trước khi truy vấn, chủ động ép đóng các ca
     * thi đã hết giờ để trạng thái luôn đúng theo thời gian thực, không phụ thuộc vào
     * chu kỳ chạy của tác vụ nền.
     */
    @Transactional
    public Page<ThiSinh> findDangQuanLy(Pageable pageable) {
        caThiService.dongCacCaThiDaKetThuc();
        return thiSinhRepository.findByCaThi_TrangThaiNot(CaThi.TrangThaiCaThi.HOAN_THANH, pageable);
    }

    /**
     * Giống {@link #findDangQuanLy(Pageable)} nhưng có thêm tìm kiếm/lọc: từ khoá (khớp
     * Mã SV hoặc Họ tên), Lớp (chứa), Khoa (đúng khoa). Truyền null/rỗng để bỏ qua 1 điều
     * kiện lọc — khi cả 3 đều trống, kết quả giống hệt findDangQuanLy().
     */
    @Transactional
    public Page<ThiSinh> timKiemDangQuanLy(String keyword, String lop, Long khoaId, Pageable pageable) {
        caThiService.dongCacCaThiDaKetThuc();
        return thiSinhRepository.timKiemDangQuanLy(CaThi.TrangThaiCaThi.HOAN_THANH, keyword, lop, khoaId, pageable);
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
        kiemTraTrungGio(tatCaCaThiCanKiemTra);

        java.util.List<ThiSinh> daTao = new java.util.ArrayList<>();
        for (CaThi caThi : caThiDuocChon) {
            ThiSinh thiSinh = new ThiSinh();
            thiSinh.setCaThi(caThi);
            thiSinh.setMaSv(maSv);
            thiSinh.setHoTen(dto.getHoTen());
            thiSinh.setNgaySinh(dto.getNgaySinh());
            thiSinh.setLop(dto.getLop());
            thiSinh.setKhoa(timKhoaTheoId(dto.getKhoaId()));
            thiSinh.setKhoaHoc(timKhoaHocTheoId(dto.getKhoaHocId()));
            thiSinh.setTrangThai(ThiSinh.TrangThaiThiSinh.BINH_THUONG);
            daTao.add(thiSinhRepository.save(thiSinh));
        }
        return daTao;
    }

    private void kiemTraTrungGio(java.util.List<CaThi> caThiCanKiemTra) {
        for (int i = 0; i < caThiCanKiemTra.size(); i++) {
            for (int j = i + 1; j < caThiCanKiemTra.size(); j++) {
                CaThi a = caThiCanKiemTra.get(i);
                CaThi b = caThiCanKiemTra.get(j);
                if (a.getId().equals(b.getId())) continue;
                if (biTrungGio(a, b)) {
                    String tenMonA = a.getKyThiMonThi() != null && a.getKyThiMonThi().getMonThi() != null
                            ? a.getKyThiMonThi().getMonThi().getTenMon() : ("ca thi #" + a.getId());
                    String tenMonB = b.getKyThiMonThi() != null && b.getKyThiMonThi().getMonThi() != null
                            ? b.getKyThiMonThi().getMonThi().getTenMon() : ("ca thi #" + b.getId());
                    throw new BusinessException("Không thể đăng ký: môn '" + tenMonA + "' và môn '" + tenMonB
                            + "' bị trùng ca thi (cùng ngày, giao giờ thi).");
                }
            }
        }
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

    /**
     * Trong toàn bộ lịch sử đăng ký của 1 mã SV, tìm đúng 1 lượt đăng ký "đang được xem"
     * hiện tại: là lượt thuộc ca thi SẮP TỚI GẦN NHẤT (hoặc đang diễn ra) theo thời gian
     * thực — không bao giờ là một ca thi đã trôi qua (đã đóng). Nếu thí sinh không còn
     * ca thi nào sắp tới/đang diễn ra (toàn bộ đều đã qua), trả về null — khi đó màn
     * hình không hiển thị nhãn "Đang xem" ở bất kỳ dòng nào, thay vì gán bừa vào một
     * ca thi trong quá khứ.
     */
    @Transactional
    public ThiSinh timDangKyDangXemTheoMaSv(String maSv) {
        caThiService.dongCacCaThiDaKetThuc();
        java.util.List<ThiSinh> tatCa = thiSinhRepository.findByMaSvOrderByCaThiIdDesc(maSv);
        ThiSinh ganNhat = null;
        java.time.LocalDateTime thoiDiemGanNhat = null;
        for (ThiSinh ts : tatCa) {
            CaThi ca = ts.getCaThi();
            if (ca == null || ca.isDaKetThucTheoThoiGian()) {
                continue; // bỏ qua các ca thi đã trôi qua
            }
            java.time.LocalDateTime batDau = ca.getThoiDiemBatDau();
            if (batDau == null) continue;
            if (thoiDiemGanNhat == null || batDau.isBefore(thoiDiemGanNhat)) {
                ganNhat = ts;
                thoiDiemGanNhat = batDau;
            }
        }
        return ganNhat;
    }

    // =====================================================================
    // Lịch sử thi theo kỳ thi: toàn bộ thí sinh đã dự thi trong 1 kỳ thi được chọn.
    // =====================================================================
    @Transactional(readOnly = true)
    public Page<ThiSinh> findByKyThiId(Long kyThiId, Pageable pageable) {
        return thiSinhRepository.findByCaThi_KyThiMonThi_KyThi_IdOrderByHoTenAsc(kyThiId, pageable);
    }
}
