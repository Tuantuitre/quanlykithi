package com.truong.quanlykythi;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
public class BCryptGen {
    public static void main(String[] args) {
        System.out.println("HASH_IS:" + new BCryptPasswordEncoder().encode("admin123"));
    }
}
