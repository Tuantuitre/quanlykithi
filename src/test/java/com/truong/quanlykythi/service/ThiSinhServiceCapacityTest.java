package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.ThiSinhDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ThiSinhServiceCapacityTest {

    @Mock
    private ThiSinhRepository thiSinhRepository;

    @Mock
    private CaThiRepository caThiRepository;

    @Mock
    private PhongThiRepository phongThiRepository;

    @Mock
    private NguoiDungRepository nguoiDungRepository;

    @Mock
    private CaThiPhongThiRepository caThiPhongThiRepository;

    @InjectMocks
    private ThiSinhService thiSinhService;

    private ThiSinhDTO dto;
    private CaThi caThi;
    private PhongThi phongThi;
    private NguoiDung nguoiDung;

    @BeforeEach
    void setUp() {
        dto = new ThiSinhDTO();
        dto.setMaSv("SV001");
        dto.setPhongThiId(1L);

        caThi = new CaThi();
        caThi.setGioBatDau(java.time.LocalTime.of(7, 30));
        caThi.setGioKetThuc(java.time.LocalTime.of(9, 0));
        KyThiMonThi ktmt = new KyThiMonThi();
        ktmt.setId(1L);
        ktmt.setNgayThi(java.time.LocalDate.now().plusDays(10));
        caThi.setKyThiMonThi(ktmt);

        phongThi = new PhongThi();
        phongThi.setId(1L);
        phongThi.setTenPhong("P101");
        phongThi.setSucChua(30);

        nguoiDung = new NguoiDung();
        nguoiDung.setMaNd("SV001");
    }

    @Test
    void shouldThrowExceptionWhenCapacityIsFull() {
        when(nguoiDungRepository.findByMaNdAndVaiTro(dto.getMaSv(), NguoiDung.VaiTro.SINH_VIEN)).thenReturn(Optional.of(nguoiDung));
        when(caThiRepository.findById(1L)).thenReturn(Optional.of(caThi));
        when(phongThiRepository.findById(dto.getPhongThiId())).thenReturn(Optional.of(phongThi));
        
        when(caThiPhongThiRepository.existsByCaThiIdAndPhongThiId(1L, dto.getPhongThiId())).thenReturn(true);
        when(thiSinhRepository.countByCaThiIdAndPhongThiId(1L, dto.getPhongThiId())).thenReturn(30L);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            thiSinhService.them(1L, dto);
        });

        assertTrue(exception.getMessage().contains("đã đủ sức chứa"));
    }
}
