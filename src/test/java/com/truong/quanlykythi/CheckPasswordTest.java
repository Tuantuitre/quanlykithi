package com.truong.quanlykythi;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class CheckPasswordTest {

    @Test
    public void testPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = "$2a$10$IdEnPRlzWfaNdDTS1VJO9ubWnmeCfAOLP9W0e.P5QKsQj/S7qLr7C";
        boolean isMatch = encoder.matches("123456", hash);
        System.out.println("=============================================");
        System.out.println("DOES 123456 MATCH THE HASH? " + isMatch);
        System.out.println("=============================================");
        
        System.out.println("HASH FOR 123456: " + encoder.encode("123456"));
    }
}
