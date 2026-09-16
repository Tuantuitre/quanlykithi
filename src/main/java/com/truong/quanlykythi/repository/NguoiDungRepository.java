package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.NguoiDung;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface NguoiDungRepository extends JpaRepository<NguoiDung, Long> {
    Optional<NguoiDung> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    java.util.List<NguoiDung> findByVaiTro(NguoiDung.VaiTro vaiTro);
    org.springframework.data.domain.Page<NguoiDung> findByVaiTroOrderByCreatedAtDesc(NguoiDung.VaiTro vaiTro, org.springframework.data.domain.Pageable pageable);
    org.springframework.data.domain.Page<NguoiDung> findAllByOrderByCreatedAtDesc(org.springframework.data.domain.Pageable pageable);
    Optional<NguoiDung> findByMaNdAndVaiTro(String maNd, NguoiDung.VaiTro vaiTro);
    Optional<NguoiDung> findFirstByHoTenAndVaiTro(String hoTen, NguoiDung.VaiTro vaiTro);
    long countByKhoaId(Long khoaId);
}
