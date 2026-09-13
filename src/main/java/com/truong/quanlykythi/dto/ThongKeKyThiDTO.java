package com.truong.quanlykythi.dto;

import lombok.Data;
import java.util.List;

@Data
public class ThongKeKyThiDTO {
    private Long kyThiId;
    private String tenKyThi;
    
    private int tongSoCaThi;
    private int tongSoPhongThi;
    private int tongSoThiSinh;

    // Trạng thái thí sinh trong kỳ thi hiện tại — phục vụ biểu đồ tròn.
    private long soThiSinhBinhThuong;
    private long soThiSinhCamThi;

    // Trạng thái ca thi trong kỳ thi hiện tại — phục vụ biểu đồ tròn.
    private long soCaThiChuaHoanThanh;
    private long soCaThiDangCoiThi;
    private long soCaThiHoanThanh;
    
    private List<GiamThiThongKeDTO> giamThiThongKes;

    // Danh sách toàn bộ kỳ thi — dùng cho bộ chọn "xem từng học kỳ".
    private List<com.truong.quanlykythi.entity.KyThi> danhSachKyThi;

    // Thống kê giảng viên coi thi TỔNG HỢP TẤT CẢ các kỳ thi (toàn hệ thống).
    private List<GiamThiThongKeDTO> giamThiToanHeThong;

    // So sánh quy mô thí sinh giữa các kỳ thi.
    private List<KyThiSoSanhDTO> soSanhKyThi;
}
