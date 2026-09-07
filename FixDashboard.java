import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

public class FixDashboard {
    public static void main(String[] args) throws Exception {
        String path = "D:\\GITHUB\\hethongquanlykythi\\src\\main\\resources\\templates\\admin\\dashboard.html";
        String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);

        // KPI 2: tongCaThi
        content = content.replace(
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\">--</span>\n                        <span class=\"font-label-md text-label-md text-outline\">ca thi</span>",
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\" th:text=\"${tongCaThi != null ? tongCaThi : 0}\">0</span>\n                        <span class=\"font-label-md text-label-md text-outline\">ca thi</span>"
        );
        content = content.replace("Đang chờ dữ liệu Phase 2", "Đã lập lịch");

        // KPI 3: tongThiSinh
        content = content.replace(
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\">--</span>\n                        <span class=\"font-label-md text-label-md text-outline\">lượt</span>",
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\" th:text=\"${tongThiSinh != null ? tongThiSinh : 0}\">0</span>\n                        <span class=\"font-label-md text-label-md text-outline\">thí sinh</span>"
        );
        content = content.replace("Chờ chạy thuật toán", "Tổng số thí sinh");

        // KPI 4: tongPhongThi
        content = content.replace(
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\">--</span>\n                        <span class=\"font-label-md text-label-md text-outline\">phòng/ngày</span>",
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\" th:text=\"${tongPhongThi != null ? tongPhongThi : 0}\">0</span>\n                        <span class=\"font-label-md text-label-md text-outline\">phòng thi</span>"
        );
        content = content.replace("<span class=\"text-primary font-semibold\">--%</span>\n                        <span class=\"text-outline\">công suất</span>", "<span class=\"text-primary font-semibold\">Tổng số</span>\n                        <span class=\"text-outline\">phòng thi</span>");

        // KPI 5: tongGiamThi and tongPhanCong
        content = content.replace(
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\">--/--</span>",
            "<span class=\"font-display-lg text-display-lg font-bold text-on-surface tracking-tight\" th:text=\"${tongPhanCong + '/' + tongGiangVien}\">0/0</span>"
        );
        content = content.replace("Đang chờ dữ liệu phân công", "Lượt phân công / Tổng cán bộ");

        Files.write(Paths.get(path), content.getBytes(StandardCharsets.UTF_8));
    }
}