package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {
    Optional<NguoiDung> findByEmail(String email);
    boolean existsByEmail(String email);
    java.util.List<NguoiDung> findByVaiTro(NguoiDung.VaiTro vaiTro);
    Optional<NguoiDung> findByMaNdAndVaiTro(String maNd, NguoiDung.VaiTro vaiTro);
    Optional<NguoiDung> findFirstByHoTenAndVaiTro(String hoTen, NguoiDung.VaiTro vaiTro);
}
