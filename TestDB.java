import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestDB {
    public static void main(String[] args) {
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/quan_ly_ky_thi?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", "root", "123456");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT email, mat_khau FROM nguoi_dung WHERE email='admin@eaut.edu.vn'");
            if (rs.next()) {
                System.out.println("Email: " + rs.getString("email"));
                System.out.println("Hash in DB: " + rs.getString("mat_khau"));
            } else {
                System.out.println("User admin@eaut.edu.vn not found in DB.");
                
                // fallback check if old admin exists
                rs = stmt.executeQuery("SELECT email, mat_khau FROM nguoi_dung WHERE vai_tro='ADMIN'");
                while(rs.next()) {
                    System.out.println("Admin found: " + rs.getString("email") + " - " + rs.getString("mat_khau"));
                }
            }
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
