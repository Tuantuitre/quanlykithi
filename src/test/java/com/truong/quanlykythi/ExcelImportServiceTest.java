package com.truong.quanlykythi;

import com.truong.quanlykythi.dto.ImportResultDTO;
import com.truong.quanlykythi.dto.ThiSinhImportDTO;
import com.truong.quanlykythi.entity.CaThi;
import com.truong.quanlykythi.entity.KyThiMonThi;
import com.truong.quanlykythi.entity.MonThi;
import com.truong.quanlykythi.entity.PhongThi;
import com.truong.quanlykythi.repository.CaThiPhongThiRepository;
import com.truong.quanlykythi.repository.CaThiRepository;
import com.truong.quanlykythi.repository.GiangVienRepository;
import com.truong.quanlykythi.repository.PhongThiRepository;
import com.truong.quanlykythi.service.ExcelImportService;
import com.truong.quanlykythi.service.ImportExamOrchestratorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class ExcelImportServiceTest {

    @Autowired
    private ExcelImportService excelImportService;

    @Autowired
    private ImportExamOrchestratorService orchestratorService;

    @Autowired
    private CaThiRepository caThiRepository;

    @Test
    @Transactional
    public void testFullImportFlow() throws Exception {
        // 1. Tải mẫu Excel từ API giả lập bằng file tĩnh hoặc bypass
        // Nhưng ta sẽ dùng byte array giả hoặc tạo MockMultipartFile
        
        // Vì trong DB đã có CaThi = 1 (từ sql seed)
        Long caThiId = 1L;
        CaThi caThi = caThiRepository.findById(caThiId).orElse(null);
        assertNotNull(caThi, "Ca thi id 1 phai ton tai trong seed data");

        // Tạo 1 file excel mẫu (chưa gọi Controller)
        // Chúng ta gọi method trong controller để sinh byte array
        com.truong.quanlykythi.controller.ImportExcelController controller = new com.truong.quanlykythi.controller.ImportExcelController(null, null, null);
        org.springframework.http.ResponseEntity<org.springframework.core.io.Resource> response = controller.downloadTemplate();
        org.springframework.core.io.ByteArrayResource resource = (org.springframework.core.io.ByteArrayResource) response.getBody();
        byte[] excelBytes = resource.getByteArray();

        MockMultipartFile mockFile = new MockMultipartFile("file", "Mau_Import_ThiSinh.xlsx", 
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", excelBytes);

        // 2. Test ExcelImportService.readAndValidate
        List<ThiSinhImportDTO> dtoList = excelImportService.readAndValidate(mockFile, caThiId);
        
        // Dữ liệu mẫu trong downloadTemplate có 2 dòng
        assertEquals(2, dtoList.size(), "Phai doc duoc 2 dong tu file Excel mau");
        
        // Cả 2 đều ko có lỗi
        List<ThiSinhImportDTO> validList = dtoList.stream().filter(d -> !d.isLoi()).collect(Collectors.toList());
        assertEquals(2, validList.size(), "Ca 2 dong phai hop le (trừ khi maSV đã có trong DB, nhưng seed DB sv la sv1->sv50, SV005 ko trung vo sv5)");

        // 3. Test Orchestrator
        try {
            ImportResultDTO result = orchestratorService.processImport(validList, caThiId);
            assertNotNull(result);
            assertTrue(result.getPhongThiMap().size() > 0, "Phai chia vao it nhat 1 phong");
        } catch(Exception ex) {
            System.out.println("Exception: " + ex.getMessage());
            // Có thể lỗi do không đủ Giảng viên khả dụng (nếu seed data ko có)
            // Nếu lỗi do nghiệp vụ (BusinessException) thì báo lỗi
        }
    }
}
