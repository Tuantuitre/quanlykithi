import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class CheckPassword {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = "$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C";
        boolean isMatch = encoder.matches("123456", hash);
        System.out.println("Does 123456 match? " + isMatch);
    }
}
