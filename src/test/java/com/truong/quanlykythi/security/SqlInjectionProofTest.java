package com.truong.quanlykythi.security;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.entity.NhatKyHeThong;
import com.truong.quanlykythi.entity.NhatKyHeThong.LoaiNhatKy;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import com.truong.quanlykythi.repository.NhatKyHeThongRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * KHÔNG phải test vá lỗi — project hiện KHÔNG bị SQL Injection (toàn bộ @Query dùng
 * JPQL tham số hoá :param/@Param, không có nativeQuery/JdbcTemplate/Statement nối chuỗi
 * tay). Bộ test này CHỨNG MINH điều đó bằng cách thử các payload SQL Injection kinh điển
 * và khẳng định chúng luôn được coi là literal string cần tìm — không bao giờ được thực
 * thi như một phần câu lệnh SQL (tức không trả về toàn bộ bảng, không phá vỡ điều kiện
 * WHERE). Xem thêm docs/bao-mat/quy-tac-chong-sql-injection.md.
 */
@DataJpaTest
class SqlInjectionProofTest {

    @Autowired
    private NhatKyHeThongRepository nhatKyHeThongRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @BeforeEach
    void seedData() {
        // Vài dòng dữ liệu hợp lệ để chắc chắn bảng KHÔNG rỗng — nếu injection thành
        // công (ví dụ biến điều kiện WHERE thành luôn đúng), test sẽ thấy các dòng này
        // bị trả về dù từ khoá tìm kiếm hoàn toàn không khớp.
        nhatKyHeThongRepository.save(NhatKyHeThong.builder()
                .loaiNhatKy(LoaiNhatKy.DANG_NHAP)
                .taiKhoan("admin@truong.edu.vn")
                .hanhDong("Đăng nhập thành công")
                .moTa("Tài khoản: admin@truong.edu.vn")
                .ketQua(NhatKyHeThong.KetQua.THANH_CONG)
                .thoiGian(LocalDateTime.now())
                .build());
        nhatKyHeThongRepository.save(NhatKyHeThong.builder()
                .loaiNhatKy(LoaiNhatKy.HANH_VI_ADMIN)
                .taiKhoan("giangvien1@truong.edu.vn")
                .hanhDong("Cập nhật phòng thi")
                .moTa("Đã cập nhật phòng thi: P101")
                .ketQua(NhatKyHeThong.KetQua.THANH_CONG)
                .thoiGian(LocalDateTime.now())
                .build());

        nguoiDungRepository.save(NguoiDung.builder()
                .maNd("SV001")
                .hoTen("Nguyễn Văn A")
                .email("sv001@truong.edu.vn")
                .matKhau("$2a$10$abcdefghijklmnopqrstuv")
                .vaiTro(NguoiDung.VaiTro.SINH_VIEN)
                .kichHoat(true)
                .build());
        nguoiDungRepository.save(NguoiDung.builder()
                .maNd("SV002")
                .hoTen("Trần Thị B")
                .email("sv002@truong.edu.vn")
                .matKhau("$2a$10$abcdefghijklmnopqrstuv")
                .vaiTro(NguoiDung.VaiTro.SINH_VIEN)
                .kichHoat(true)
                .build());
    }

    @Test
    void timKiem_voiPayloadTautology_khongTraVeToanBoBang() {
        // Payload kinh điển: nếu keyword được nối thẳng vào câu SQL (không tham số hoá),
        // điều kiện LIKE sẽ bị "thoát" ra và biến WHERE thành luôn đúng -> trả về hết bảng.
        String payload = "' OR '1'='1' -- ";

        var page = nhatKyHeThongRepository.timKiem(null, null, null, payload, PageRequest.of(0, 20));

        // Vì :keyword được tham số hoá, chuỗi trên chỉ được hiểu là một literal string cần
        // tìm trong các cột — không khớp dữ liệu nào đã seed -> kết quả phải RỖNG.
        assertTrue(page.getContent().isEmpty(),
                "Nghi ngờ SQL Injection: payload tautology lại trả về dữ liệu!");
    }

    @Test
    void timKiem_voiPayloadUnionSelect_khongLamHongTruyVan() {
        String payload = "x' UNION SELECT * FROM nguoi_dung -- ";

        // Nếu có injection, câu lệnh sẽ vỡ cú pháp SQL hoặc trả kết quả bất thường.
        // Với JPQL tham số hoá, lời gọi này phải chạy bình thường và trả rỗng.
        var page = nhatKyHeThongRepository.timKiem(null, null, null, payload, PageRequest.of(0, 20));

        assertTrue(page.getContent().isEmpty());
    }

    @Test
    void findByMaNdAndVaiTro_voiPayloadSql_khongTraVeNguoiKhac() {
        // Mô phỏng đúng luồng ApiSinhVienController: query đến từ path variable của
        // người dùng, dùng derived query method (Spring Data tự tham số hoá).
        String payload = "SV001' OR '1'='1";

        Optional<NguoiDung> ketQua = nguoiDungRepository.findByMaNdAndVaiTro(payload, NguoiDung.VaiTro.SINH_VIEN);

        // Payload không khớp đúng mã sinh viên nào -> phải rỗng, TUYỆT ĐỐI không được trả
        // về "SV001" (dấu hiệu injection: điều kiện bị biến thành luôn đúng).
        assertFalse(ketQua.isPresent(),
                "Nghi ngờ SQL Injection: payload lại khớp được với một sinh viên!");
    }

    @Test
    void tongSoBanGhi_khongDoiSauCacTruyVanPayload() {
        // Payload có chứa cú pháp phá hoại (DROP/DELETE) — nếu bằng cách nào đó lọt vào
        // được câu SQL thật sự, số bản ghi trong bảng sẽ thay đổi. Với tham số hoá, các
        // truy vấn này không có tác dụng gì ngoài việc tìm literal string.
        long soLuongTruoc = nguoiDungRepository.count();

        nguoiDungRepository.findByMaNdAndVaiTro("x'; DROP TABLE nguoi_dung; --", NguoiDung.VaiTro.SINH_VIEN);
        nguoiDungRepository.findFirstByHoTenAndVaiTro("x'; DELETE FROM nguoi_dung; --", NguoiDung.VaiTro.SINH_VIEN);

        long soLuongSau = nguoiDungRepository.count();
        assertEquals(soLuongTruoc, soLuongSau, "Bảng nguoi_dung bị thay đổi sau truy vấn chứa payload phá hoại!");
    }
}
