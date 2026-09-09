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

    public int autoAssignRooms() {
        int assignedCount = 0;
        java.util.List<CaThi> allCaThi = caThiRepository.findAll();
        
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
}
