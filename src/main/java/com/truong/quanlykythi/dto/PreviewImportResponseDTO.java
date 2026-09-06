package com.truong.quanlykythi.dto;

import lombok.Data;
import java.util.List;

@Data
public class PreviewImportResponseDTO {
    private List<ThiSinhImportDTO> danhSachHopLe;
    private List<ThiSinhImportDTO> danhSachLoi;
    private int tongSo;
    private int soLopLe;
    private int soLoi;
}
