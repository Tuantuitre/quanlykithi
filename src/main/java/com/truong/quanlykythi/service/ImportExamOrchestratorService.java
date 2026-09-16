package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.ImportResultDTO;
import com.truong.quanlykythi.dto.ThiSinhImportDTO;
import com.truong.quanlykythi.entity.*;
import com.truong.quanlykythi.entity.PhanCongCoiThi.VaiTroGiamThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.KhoaHocRepository;
import com.truong.quanlykythi.repository.KhoaRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import com.truong.quanlykythi.util.VietnameseNameSortUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ImportExamOrchestratorService {

    private final PhongThiAssignmentService phongThiAssignmentService;
    private final GiangVienAssignmentService giangVienAssignmentService;
    private final ThiSinhRepository thiSinhRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;
    private final CaThiService caThiService;
    private final KhoaRepository khoaRepository;
    private final KhoaHocRepository khoaHocRepository;

    public ImportExamOrchestratorService(PhongThiAssignmentService phongThiAssignmentService,
                                         GiangVienAssignmentService giangVienAssignmentService,
                                         ThiSinhRepository thiSinhRepository,
                                         PhanCongCoiThiRepository phanCongCoiThiRepository,
                                         CaThiService caThiService,
                                         KhoaRepository khoaRepository,
                                         KhoaHocRepository khoaHocRepository) {
        this.phongThiAssignmentService = phongThiAssignmentService;
        this.giangVienAssignmentService = giangVienAssignmentService;
        this.thiSinhRepository = thiSinhRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
        this.caThiService = caThiService;
        this.khoaRepository = khoaRepository;
        this.khoaHocRepository = khoaHocRepository;
    }

    @Transactional
    public ImportResultDTO processImport(List<ThiSinhImportDTO> validStudents, Long caThiId) {
        if (validStudents == null || validStudents.isEmpty()) {
            throw new BusinessException("Danh sách sinh viên rỗng.");
        }

        CaThi caThi = caThiService.findById(caThiId);

        // 1. Sắp xếp theo tên tiếng Việt
        VietnameseNameSortUtil.sort(validStudents);

        // 2. Chia phòng thi
        Map<PhongThi, List<ThiSinhImportDTO>> phongToStudents = phongThiAssignmentService.assignRooms(validStudents, caThiId);

        // Lấy danh sách các phòng thi để gán GV
        List<PhongThi> phongs = new ArrayList<>(phongToStudents.keySet());

        // 3. Gán Giảng viên coi thi
        Map<PhongThi, List<GiangVien>> phongToGvs = giangVienAssignmentService.assignInvigilators(caThi, phongs);

        // 4. Lưu vào CSDL
        Map<PhongThi, List<ThiSinh>> savedPhongToStudents = new java.util.LinkedHashMap<>();

        for (PhongThi pt : phongs) {
            List<ThiSinhImportDTO> dtoList = phongToStudents.get(pt);
            List<ThiSinh> entityList = new ArrayList<>();

            // Lưu thí sinh
            for (ThiSinhImportDTO dto : dtoList) {
                ThiSinh ts = new ThiSinh();
                ts.setCaThi(caThi);
                ts.setPhongThi(pt);
                ts.setMaSv(dto.getMaSv());
                ts.setHoTen(dto.getHoTen());
                ts.setLop(dto.getLop());
                if (dto.getKhoaId() != null) {
                    khoaRepository.findById(dto.getKhoaId()).ifPresent(ts::setKhoa);
                }
                if (dto.getKhoaHocId() != null) {
                    khoaHocRepository.findById(dto.getKhoaHocId()).ifPresent(ts::setKhoaHoc);
                }
                ts.setSbd(""); // SBD sẽ được tạo lúc khác, hoặc generate ở đây nếu có yêu cầu
                ts.setTrangThai(ThiSinh.TrangThaiThiSinh.BINH_THUONG);
                
                thiSinhRepository.save(ts);
                entityList.add(ts);
            }
            savedPhongToStudents.put(pt, entityList);

            // Lưu phân công coi thi
            List<GiangVien> dsGv = phongToGvs.get(pt);
            if (dsGv != null && dsGv.size() >= 2) {
                PhanCongCoiThi pc1 = new PhanCongCoiThi();
                pc1.setCaThi(caThi);
                pc1.setPhongThi(pt);
                pc1.setGiangVien(dsGv.get(0));
                pc1.setVaiTro(VaiTroGiamThi.GIAM_THI_1);
                phanCongCoiThiRepository.save(pc1);

                PhanCongCoiThi pc2 = new PhanCongCoiThi();
                pc2.setCaThi(caThi);
                pc2.setPhongThi(pt);
                pc2.setGiangVien(dsGv.get(1));
                pc2.setVaiTro(VaiTroGiamThi.GIAM_THI_2);
                phanCongCoiThiRepository.save(pc2);
            }
        }

        // Tạo kết quả trả về
        ImportResultDTO result = new ImportResultDTO();
        result.setCaThiId(caThiId);
        result.setPhongThiMap(savedPhongToStudents);
        result.setPhanCongGvMap(phongToGvs);

        return result;
    }
}
