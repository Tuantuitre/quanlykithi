package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.Khoa;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface KhoaRepository extends JpaRepository<Khoa, Long> {

    boolean existsByMaKhoa(String maKhoa);

    boolean existsByMaKhoaAndIdNot(String maKhoa, Long id);

    Optional<Khoa> findByMaKhoaIgnoreCase(String maKhoa);

    Optional<Khoa> findByTenKhoaIgnoreCase(String tenKhoa);

    List<Khoa> findAllByOrderByTenKhoaAsc();
}
