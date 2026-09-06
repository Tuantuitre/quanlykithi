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
    
    private List<GiamThiThongKeDTO> giamThiThongKes;
}
