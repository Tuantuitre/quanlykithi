package com.truong.quanlykythi;

import com.truong.quanlykythi.entity.NguoiDung;
import com.truong.quanlykythi.repository.NguoiDungRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DebugPasswordRunner5 implements CommandLineRunner {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;

    public DebugPasswordRunner5(NguoiDungRepository nguoiDungRepository, PasswordEncoder passwordEncoder) {
        this.nguoiDungRepository = nguoiDungRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("DEBUGGING USERS 5:");
        List<NguoiDung> users = nguoiDungRepository.findAll();
        for (NguoiDung u : users) {
            if (u.getVaiTro() == NguoiDung.VaiTro.GIANG_VIEN) {
                u.setMatKhau(passwordEncoder.encode("123456"));
                nguoiDungRepository.save(u);
                System.out.println("FORCED " + u.getEmail() + " TO 123456 BCRYPT");
            }
        }
    }
}