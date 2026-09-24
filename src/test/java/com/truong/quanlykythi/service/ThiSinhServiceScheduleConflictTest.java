package com.truong.quanlykythi.service;

import com.truong.quanlykythi.dto.ThiSinhDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.ThiSinh;
import com.truong.quanlykythi.exception.BusinessException;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.ThiSinhRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ThiSinhServiceScheduleConflictTest {

    @Mock
    private ThiSinhRepository thiSinhRepository;

    @Mock
    private CaThiRepository caThiRepository;

    @Mock
    private NguoiDungRepository nguoiDungRepository;

    @InjectMocks
    private ThiSinhService thiSinhService;

    private ThiSinhDTO dto;
    private CaThi caThiDangDangKy;
    private CaThi caThiDaDangKy;
    private NguoiDung nguoiDung;
    private ThiSinh thiSinhDaCo;

    @BeforeEach
    void setUp() {
        dto = new ThiSinhDTO();
        dto.setMaSv("SV001");

        nguoiDung = new NguoiDung();
        nguoiDung.setMaNd("SV001");

        caThiDangDangKy = new CaThi();
        caThiDangDangKy.setId(1L);
        caThiDangDangKy.setGioBatDau(LocalTime.of(7, 30));
        caThiDangDangKy.setGioKetThuc(LocalTime.of(9, 0));
        KyThiMonThi ktmt1 = new KyThiMonThi();
        ktmt1.setNgayThi(LocalDate.now().plusDays(10));
        MonThi mt1 = new MonThi();
        mt1.setTenMon("Mon 1");
        ktmt1.setMonThi(mt1);
        caThiDangDangKy.setKyThiMonThi(ktmt1);

        caThiDaDangKy = new CaThi();
        caThiDaDangKy.setId(2L);
        caThiDaDangKy.setGioBatDau(LocalTime.of(8, 0));
        caThiDaDangKy.setGioKetThuc(LocalTime.of(9, 30));
        KyThiMonThi ktmt2 = new KyThiMonThi();
        ktmt2.setNgayThi(LocalDate.now().plusDays(10));
        MonThi mt2 = new MonThi();
        mt2.setTenMon("Mon 2");
        ktmt2.setMonThi(mt2);
        caThiDaDangKy.setKyThiMonThi(ktmt2);

        thiSinhDaCo = new ThiSinh();
        thiSinhDaCo.setCaThi(caThiDaDangKy);
        thiSinhDaCo.setMaSv("SV001");
    }

    @Test
    void shouldThrowExceptionWhenScheduleConflicts() {
        when(nguoiDungRepository.findByMaNdAndVaiTro(dto.getMaSv(), NguoiDung.VaiTro.SINH_VIEN)).thenReturn(Optional.of(nguoiDung));
        when(caThiRepository.findById(1L)).thenReturn(Optional.of(caThiDangDangKy));
        
        when(thiSinhRepository.findByMaSvOrderByCaThiIdDesc(dto.getMaSv()))
            .thenReturn(Collections.singletonList(thiSinhDaCo));

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            thiSinhService.them(1L, dto);
        });

        assertTrue(exception.getMessage().contains("bị trùng ca thi"));
    }
}
