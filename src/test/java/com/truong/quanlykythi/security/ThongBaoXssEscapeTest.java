package com.truong.quanlykythi.security;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.ThongBao;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.ThongBaoRepository;
import com.truong.quanlykythi.service.ThongBaoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Chứng minh Phase 4 (vá Stored XSS) đã có hiệu lực: bất kỳ chuỗi HTML/script nào đi
 * vào tieuDe/noiDung của ThongBao đều bị escape TRƯỚC KHI lưu xuống DB, nên khi hiển thị
 * lại (kể cả nơi nào lỡ dùng innerHTML) cũng không thể thực thi được.
 */
@ExtendWith(MockitoExtension.class)
class ThongBaoXssEscapeTest {

    @Mock
    private ThongBaoRepository thongBaoRepository;

    @Mock
    private NguoiDungRepository nguoiDungRepository;

    @Test
    void taoThongBaoChoAdmin_escapeNoiDungDocHai() {
        ThongBaoService service = new ThongBaoService(thongBaoRepository, nguoiDungRepository);

        NguoiDung admin = NguoiDung.builder().id(1L).vaiTro(NguoiDung.VaiTro.ADMIN).build();
        when(nguoiDungRepository.findByVaiTro(NguoiDung.VaiTro.ADMIN)).thenReturn(List.of(admin));

        String payloadDocHai = "<img src=x onerror=fetch('/steal?c='+document.cookie)>";
        service.taoThongBaoChoAdmin("Quan ly phong thi", "Da cap nhat phong thi: " + payloadDocHai,
                ThongBao.LoaiThongBao.HOAT_DONG_CRUD);

        ArgumentCaptor<ThongBao> captor = ArgumentCaptor.forClass(ThongBao.class);
        verify(thongBaoRepository).save(captor.capture());

        String noiDungDaLuu = captor.getValue().getNoiDung();
        assertFalse(noiDungDaLuu.contains("<img"), "Payload HTML sống sót chưa bị escape: " + noiDungDaLuu);
        assertTrue(noiDungDaLuu.contains("&lt;img"), "Nội dung phải được escape thành &lt;img...");
    }

    @Test
    void taoThongBaoChoNguoiDung_escapeTieuDeDocHai() {
        ThongBaoService service = new ThongBaoService(thongBaoRepository, nguoiDungRepository);

        NguoiDung user = NguoiDung.builder().id(2L).vaiTro(NguoiDung.VaiTro.GIANG_VIEN).build();
        when(nguoiDungRepository.findById(2L)).thenReturn(java.util.Optional.of(user));

        String payload = "<script>alert('XSS')</script>";
        service.taoThongBaoChoNguoiDung(2L, payload, "noi dung binh thuong", ThongBao.LoaiThongBao.HE_THONG);

        ArgumentCaptor<ThongBao> captor = ArgumentCaptor.forClass(ThongBao.class);
        verify(thongBaoRepository).save(captor.capture());

        String tieuDeDaLuu = captor.getValue().getTieuDe();
        assertFalse(tieuDeDaLuu.contains("<script>"));
        assertTrue(tieuDeDaLuu.contains("&lt;script&gt;"));
    }
}
