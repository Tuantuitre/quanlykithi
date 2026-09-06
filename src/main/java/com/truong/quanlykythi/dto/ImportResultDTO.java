package com.truong.quanlykythi.dto;

import com.truong.quanlykythi.entity.GiangVien;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.entity.ThiSinh;
import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ImportResultDTO {
    private Map<PhongThi, List<ThiSinh>> phongThiMap;
    private Map<PhongThi, List<GiangVien>> phanCongGvMap;
    private Long caThiId;
}
