package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.GiamThiThongKeDTO;
import com.truong.quanlykythi.dto.KyThiSoSanhDTO;
import com.truong.quanlykythi.dto.ThongKeKyThiDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.KyThi;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.KyThiRepository;
import com.truong.quanlykythi.repository.PhanCongCoiThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Dựng {@link ThongKeKyThiDTO} cho 1 kỳ thi cụ thể — dùng chung bởi trang
 * "Quản lý kỳ thi &gt; Thống kê" (ThongKeController) và mục Báo cáo thống kê
 * ngay trên Dashboard (HomeController), để tránh lặp lại logic truy vấn.
 */
@Service
public class ThongKeService {

    private final KyThiRepository kyThiRepository;
    private final CaThiRepository caThiRepository;
    private final ThiSinhRepository thiSinhRepository;
    private final CaThiPhongThiRepository caThiPhongThiRepository;
    private final PhanCongCoiThiRepository phanCongCoiThiRepository;

    public ThongKeService(KyThiRepository kyThiRepository,
                           CaThiRepository caThiRepository,
                           ThiSinhRepository thiSinhRepository,
                           CaThiPhongThiRepository caThiPhongThiRepository,
                           PhanCongCoiThiRepository phanCongCoiThiRepository) {
        this.kyThiRepository = kyThiRepository;
        this.caThiRepository = caThiRepository;
        this.thiSinhRepository = thiSinhRepository;
        this.caThiPhongThiRepository = caThiPhongThiRepository;
        this.phanCongCoiThiRepository = phanCongCoiThiRepository;
    }

    public ThongKeKyThiDTO xayDungThongKe(KyThi kyThi) {
        Long id = kyThi.getId();
        ThongKeKyThiDTO dto = new ThongKeKyThiDTO();
        dto.setKyThiId(id);
        dto.setTenKyThi(kyThi.getTenKyThi());

        dto.setTongSoCaThi((int) caThiRepository.countByKyThiMonThiKyThiId(id));
        dto.setTongSoPhongThi((int) caThiPhongThiRepository.countByCaThi_KyThiMonThi_KyThi_Id(id));
        dto.setTongSoThiSinh((int) thiSinhRepository.countByCaThi_KyThiMonThi_KyThi_Id(id));

        // Trạng thái thí sinh (bình thường / cấm thi) trong kỳ thi này.
        dto.setSoThiSinhBinhThuong(thiSinhRepository.countByCaThi_KyThiMonThi_KyThi_IdAndTrangThai(
                id, ThiSinh.TrangThaiThiSinh.BINH_THUONG));
        dto.setSoThiSinhCamThi(thiSinhRepository.countByCaThi_KyThiMonThi_KyThi_IdAndTrangThai(
                id, ThiSinh.TrangThaiThiSinh.CAM_THI));

        // Trạng thái ca thi trong kỳ thi này.
        dto.setSoCaThiChuaHoanThanh(caThiRepository.countByKyThiMonThiKyThiIdAndTrangThai(
                id, CaThi.TrangThaiCaThi.CHUA_HOAN_THANH));
        dto.setSoCaThiDangCoiThi(caThiRepository.countByKyThiMonThiKyThiIdAndTrangThai(
                id, CaThi.TrangThaiCaThi.DANG_COI_THI));
        dto.setSoCaThiHoanThanh(caThiRepository.countByKyThiMonThiKyThiIdAndTrangThai(
                id, CaThi.TrangThaiCaThi.HOAN_THANH));

        List<GiamThiThongKeDTO> giamThiThongKes = phanCongCoiThiRepository.countCaThiByGiangVienInKyThi(id);
        dto.setGiamThiThongKes(giamThiThongKes);

        // Danh sách toàn bộ kỳ thi — cho bộ chọn "xem từng học kỳ". Sắp xếp theo THỜI GIAN
        // THỰC TẾ của kỳ thi (ngày bắt đầu) mới nhất trước, KHÔNG theo thời điểm tạo bản ghi
        // — để "Học kỳ mới nhất" trong bộ chọn luôn đúng nghĩa mới nhất theo lịch, không phụ
        // thuộc thứ tự nhập liệu.
        List<KyThi> tatCaKyThi = kyThiRepository.findAllByOrderByNgayBatDauDesc();
        dto.setDanhSachKyThi(tatCaKyThi);

        // Thống kê giảng viên coi thi TỔNG HỢP TẤT CẢ các kỳ thi (toàn hệ thống).
        dto.setGiamThiToanHeThong(phanCongCoiThiRepository.countCaThiByGiangVienToanHeThong());

        // So sánh quy mô thí sinh giữa các kỳ thi.
        List<KyThiSoSanhDTO> soSanh = new ArrayList<>();
        for (KyThi kt : tatCaKyThi) {
            long tongThiSinh = thiSinhRepository.countByCaThi_KyThiMonThi_KyThi_Id(kt.getId());
            soSanh.add(new KyThiSoSanhDTO(kt.getId(), kt.getTenKyThi(), tongThiSinh));
        }
        dto.setSoSanhKyThi(soSanh);

        return dto;
    }
}
