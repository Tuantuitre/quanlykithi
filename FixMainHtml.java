import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class FixMainHtml {
    public static void main(String[] args) throws Exception {
        String path = "D:\\GITHUB\\hethongquanlykythi\\src\\main\\resources\\templates\\layout\\main.html";
        String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);

        // Replace active classes
        content = content.replace("th:classappend=\"${activeMenu == 'dashboard'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri == '/admin' or currentUri == '/admin/dashboard'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        content = content.replace("th:classappend=\"${activeMenu == 'lich-thi-tong-the'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri.startsWith('/admin/ca-thi/all')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        content = content.replace("th:classappend=\"${activeMenu == 'ky-thi'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri.startsWith('/admin/ky-thi') and !currentUri.startsWith('/admin/ky-thi-mon-thi')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        content = content.replace("th:classappend=\"${activeMenu == 'mon-thi'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri.startsWith('/admin/ky-thi-mon-thi')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        content = content.replace("th:classappend=\"${activeMenu == 'phong-thi'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri.startsWith('/admin/phong-thi')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        content = content.replace("th:classappend=\"${activeMenu == 'thi-sinh'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri.startsWith('/admin/thi-sinh')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        content = content.replace("th:classappend=\"${activeMenu == 'giang-vien'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri.startsWith('/admin/giang-vien')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        content = content.replace("th:classappend=\"${activeMenu == 'import'} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"",
                "th:classappend=\"${currentUri.startsWith('/admin/import')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\"");

        // Replace the javascript:alert with real links and classappend
        content = content.replace("href=\"javascript:alert('Tính năng Phân công Giám thị được tích hợp vào từng Ca thi. Vui lòng vào Danh sách Kỳ thi -> Môn thi -> Ca thi để sử dụng.')\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg text-on-surface-variant hover:bg-surface-container hover:text-on-surface transition-colors\"",
                "th:href=\"@{/admin/phan-cong/all}\" th:classappend=\"${currentUri.startsWith('/admin/phan-cong')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg transition-colors\"");

        content = content.replace("href=\"javascript:alert('Tính năng Báo cáo (Tải Excel) được hiển thị dạng Nút bấm trong Danh sách Kỳ thi và Danh sách Ca thi.')\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg text-on-surface-variant hover:bg-surface-container hover:text-on-surface transition-colors\"",
                "th:href=\"@{/admin/bao-cao}\" th:classappend=\"${currentUri.startsWith('/admin/bao-cao')} ? 'bg-primary-container text-on-primary font-semibold shadow-sm' : 'text-on-surface-variant hover:bg-surface-container hover:text-on-surface'\" class=\"flex items-center gap-space-xs px-space-sm py-space-xs rounded-lg transition-colors\"");

        // Also fix the Lịch thi tổng thể href if it has any issue
        content = content.replace("href=\"javascript:alert('Lịch thi tổng thể đang được cập nhật...')\"", "th:href=\"@{/admin/ca-thi/all}\"");

        Files.write(Paths.get(path), content.getBytes(StandardCharsets.UTF_8));
    }
}