package com.truong.quanlykythi.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class KyThiMonThiFormDTO {
    
    // Nếu chọn môn thi có sẵn
    private Long monThiId;
    
    // Nếu tạo môn thi mới
    private String maMonMoi;
    private String tenMonMoi;
    private Integer thoiLuongPhutMoi;
    
    @NotNull(message = "Ngày thi không được để trống")
    private LocalDate ngayThi;
}
