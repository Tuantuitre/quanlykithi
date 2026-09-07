import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class FixCaThiController {
    public static void main(String[] args) throws Exception {
        String path = "D:/GITHUB/hethongquanlykythi/src/main/java/com/truong/quanlykythi/controller/CaThiController.java";
        String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
        
        // Find the place to inject listAllCaThi
        String searchStr = "// ===================== CA THI (thuộc KyThiMonThi) =====================";
        String injectStr = "\n    // ===================== LỊCH THI TỔNG THỂ =====================\n" +
                           "    @GetMapping(\"/admin/ca-thi/all\")\n" +
                           "    public String listAllCaThi(@RequestParam(defaultValue = \"0\") int page,\n" +
                           "                               @RequestParam(defaultValue = \"20\") int size, Model model) {\n" +
                           "        org.springframework.data.domain.Page<CaThi> caThiPage = caThiService.findAll(org.springframework.data.domain.PageRequest.of(page, size, org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC, \"kyThiMonThi.ngayThi\")));\n" +
                           "        model.addAttribute(\"caThiPage\", caThiPage);\n" +
                           "        model.addAttribute(\"activeMenu\", \"lich-thi-tong-the\");\n" +
                           "        return \"admin/ca-thi/all-list\";\n" +
                           "    }\n\n    " + searchStr;

        if (!content.contains("/admin/ca-thi/all")) {
            content = content.replace(searchStr, injectStr);
            Files.write(Paths.get(path), content.getBytes(StandardCharsets.UTF_8));
            System.out.println("Injected listAllCaThi successfully.");
        } else {
            System.out.println("listAllCaThi already exists.");
        }
    }
}