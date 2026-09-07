import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class RestoreMainHtml {
    public static void main(String[] args) throws Exception {
        String path = "D:/GITHUB/hethongquanlykythi/src/main/resources/templates/layout/main.html";
        String backup = "C:/Users/Admin/.gemini/antigravity-ide/brain/a10b5a90-faf9-4100-9eab-dad12eb834dd/scratch/main.html";
        String content = new String(Files.readAllBytes(Paths.get(backup)), StandardCharsets.UTF_8);
        
        // 1. Change first Lịch thi tổng thể href and class
        content = content.replace("<a href=\"#\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg text-on-surface-variant hover:bg-surface-container hover:text-on-surface transition-colors\">\r\n                    <span class=\"material-symbols-outlined text-[20px]\">calendar_month</span>\r\n                    <span class=\"font-label-md text-label-md\">Lịch thi tổng thể</span>\r\n                </a>", 
        "<a th:href=\"@{/admin/ca-thi/all}\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg transition-colors\" th:classappend=\" ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"><span class=\"material-symbols-outlined text-[20px]\" th:classappend=\" ? 'fill-icon' : ''\">calendar_month</span><span class=\"font-label-md text-label-md\">Lịch thi tổng thể</span></a>");

        // 2. Remove second Lịch thi tổng thể (under Quản lý kỳ thi)
        content = content.replace("<a th:href=\"@{/admin/ca-thi/all}\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg transition-colors\"\r\n                   th:classappend=\" ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\">\r\n                    <span class=\"material-symbols-outlined text-[20px]\">calendar_month</span>\r\n                    <span class=\"font-label-md text-label-md\">Lịch thi tổng thể</span>\r\n                </a>", "");
        
        // Also try Unix line endings just in case
        content = content.replace("<a th:href=\"@{/admin/ca-thi/all}\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg transition-colors\"\n                   th:classappend=\" ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\">\n                    <span class=\"material-symbols-outlined text-[20px]\">calendar_month</span>\n                    <span class=\"font-label-md text-label-md\">Lịch thi tổng thể</span>\n                </a>", "");

        // 3. Update Phân công giám thị link
        content = content.replace("href=\"javascript:alert('Tính năng Phân công Giám thị được tích hợp vào từng Ca thi. Vui lòng vào Danh sách Kỳ thi -> Môn thi -> Ca thi để sử dụng.')\"", "th:href=\"@{/admin/phan-cong/all}\"");

        // 4. Update Báo cáo link
        content = content.replace("href=\"javascript:alert('Tính năng Báo cáo (Tải Excel) được hiển thị dạng Nút bấm trong Danh sách Kỳ thi và Danh sách Ca thi.')\"", "th:href=\"@{/admin/bao-cao}\"");
        content = content.replace("<span class=\"font-label-md text-label-md\">Tra cứu &amp; In ấn</span>", "<span class=\"font-label-md text-label-md\">Báo cáo &amp; In ấn</span>");

        Files.write(Paths.get(path), content.getBytes(StandardCharsets.UTF_8));
        System.out.println("Restored main.html");
    }
}