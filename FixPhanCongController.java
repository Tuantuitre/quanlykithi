import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class FixPhanCongController {
    public static void main(String[] args) throws Exception {
        String path = "D:/GITHUB/hethongquanlykythi/src/main/java/com/truong/quanlykythi/controller/PhanCongCoiThiController.java";
        String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
        
        String injectStr = "\n    // ===================== DANH SÁCH PHÂN CÔNG TỔNG =====================\n" +
                           "    @GetMapping(\"/phan-cong/all\")\n" +
                           "    public String listAllPhanCong(@RequestParam(defaultValue = \"0\") int page,\n" +
                           "                                  @RequestParam(defaultValue = \"20\") int size, Model model) {\n" +
                           "        org.springframework.data.domain.Page<com.truong.quanlykythi.entity.CaThi> caThiPage = caThiRepository.findAll(org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, \"kyThiMonThi.ngayThi\")));\n" +
                           "        model.addAttribute(\"caThiPage\", caThiPage);\n" +
                           "        model.addAttribute(\"activeMenu\", \"phan-cong\");\n" +
                           "        return \"admin/phan-cong/all-list\";\n" +
                           "    }\n\n";

        if (!content.contains("/phan-cong/all")) {
            content = content.replace("public class PhanCongCoiThiController {", "public class PhanCongCoiThiController {" + injectStr);
            Files.write(Paths.get(path), content.getBytes(StandardCharsets.UTF_8));
            System.out.println("Injected listAllPhanCong successfully.");
        } else {
            System.out.println("listAllPhanCong already exists.");
        }
    }
}