package com.truong.quanlykythi.service;

import com.truong.quanlykythi.entity.*;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class GiangVienAssignmentService {

    private final GiangVienRepository giangVienRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;

    public GiangVienAssignmentService(GiangVienRepository giangVienRepository,
                                      PhanCongCoiThiRepository phanCongCoiThiRepository) {
        this.giangVienRepository = giangVienRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
    }

    public Map<PhongThi, List<GiangVien>> assignInvigilators(CaThi caThi, List<PhongThi> phongs) {
        // Lấy thông tin cơ bản
        String tenMonThi = caThi.getKyThiMonThi().getMonThi().getTenMon();
        LocalDate ngayThi = caThi.getKyThiMonThi().getNgayThi();
        LocalTime caStart = caThi.getGioBatDau();
        LocalTime caEnd = caThi.getGioKetThuc();

        // Lấy tất cả phân công coi thi trong ngày đó để check trùng giờ
        // (Do chưa có repository method, tạm dùng get all rồi filter bằng stream. 
        // Trong thực tế nên query bằng DB cho nhẹ)
        List<PhanCongCoiThi> allPhanCong = phanCongCoiThiRepository.findAll();
        List<PhanCongCoiThi> phanCongTrongNgay = allPhanCong.stream()
                .filter(pc -> pc.getCaThi().getKyThiMonThi().getNgayThi().equals(ngayThi))
                .collect(Collectors.toList());

        // Lấy tất cả giảng viên
        List<GiangVien> allGv = giangVienRepository.findAll();

        // Lọc ra các giảng viên KHẢ DỤNG
        List<GiangVien> availableGv = new ArrayList<>();
        for (GiangVien gv : allGv) {
            // Loại trừ giảng viên dạy chính môn này
            if (gv.getMonGiangDayChinh() != null && gv.getMonGiangDayChinh().equalsIgnoreCase(tenMonThi)) {
                continue;
            }

            // Kiểm tra trùng giờ
            boolean isBusy = false;
            for (PhanCongCoiThi pc : phanCongTrongNgay) {
                if (pc.getGiangVien().getId().equals(gv.getId())) {
                    LocalTime pcStart = pc.getCaThi().getGioBatDau();
                    LocalTime pcEnd = pc.getCaThi().getGioKetThuc();

                    // Kiểm tra xem hai khoảng thời gian có giao nhau không
                    // Điều kiện KHÔNG giao nhau: ca này kết thúc trước/bằng ca kia bắt đầu, hoặc ca này bắt đầu sau/bằng ca kia kết thúc
                    if (!(caEnd.compareTo(pcStart) <= 0 || caStart.compareTo(pcEnd) >= 0)) {
                        isBusy = true;
                        break;
                    }
                }
            }

            if (!isBusy) {
                availableGv.add(gv);
            }
        }

        // Tính số lượng giám thị cần thiết (2 người/phòng)
        int needed = phongs.size() * 2;
        if (availableGv.size() < needed) {
            throw new BusinessException("Không đủ Giảng viên khả dụng (" + availableGv.size() + 
                    ") để phân công cho " + phongs.size() + " phòng (cần " + needed + " người).");
        }

        // TODO: Sắp xếp giảng viên theo số lần đã coi thi để Round-robin cho công bằng.
        // Tạm thời để random hoặc theo id.
        Collections.shuffle(availableGv);

        Map<PhongThi, List<GiangVien>> result = new LinkedHashMap<>();
        int gvIdx = 0;
        for (PhongThi p : phongs) {
            List<GiangVien> dsGv = new ArrayList<>();
            dsGv.add(availableGv.get(gvIdx++)); // Giám thị 1
            dsGv.add(availableGv.get(gvIdx++)); // Giám thị 2
            result.put(p, dsGv);
        }

        return result;
    }
}
