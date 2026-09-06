package com.truong.quanlykythi;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordEncoderTest {
    @Test
    void testPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "123456";
        String encodedPassword = encoder.encode(rawPassword);
        System.out.println("========== NEW HASH FOR 123456: " + encodedPassword + " ==========");
        
        boolean matches = encoder.matches("123456", "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lh3y");
        System.out.println("========== MATCHES OLD HASH WITH 123456: " + matches + " ==========");
    }
}
