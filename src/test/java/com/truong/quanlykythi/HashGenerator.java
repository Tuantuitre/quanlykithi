package com.truong.quanlykythi;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGenerator {
    public static void main(String[] args) {
        System.out.println("HASH_START:" + new BCryptPasswordEncoder().encode("123456") + ":HASH_END");
    }
}
