import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;

public class CheckHtml {
    public static void main(String[] args) throws Exception {
        String path = "D:/GITHUB/hethongquanlykythi/src/main/resources/templates/layout/main.html";
        String content = new String(Files.readAllBytes(Paths.get(path)), StandardCharsets.UTF_8);
        String[] lines = content.split("\n");
        for (int i = 55; i < 70; i++) {
            if (i < lines.length) {
                System.out.println(i + ": " + lines[i]);
            }
        }
    }
}