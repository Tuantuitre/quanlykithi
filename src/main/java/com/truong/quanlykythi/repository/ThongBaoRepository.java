package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.ThongBao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ThongBaoRepository extends JpaRepository<ThongBao, Long> {

    List<ThongBao> findTop20ByNguoiDungIdOrderByCreatedAtDesc(Long nguoiDungId);

    long countByNguoiDungIdAndDaDocFalse(Long nguoiDungId);

    List<ThongBao> findByNguoiDungIdAndDaDocFalse(Long nguoiDungId);
}
