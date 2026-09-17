package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.Lop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LopRepository extends JpaRepository<Lop, Long> {

    List<Lop> findByKhoaIdOrderByTenLopAsc(Long khoaId);

    boolean existsByKhoaIdAndTenLopIgnoreCase(Long khoaId, String tenLop);

    boolean existsByKhoaIdAndTenLopIgnoreCaseAndIdNot(Long khoaId, String tenLop, Long id);

    long countByKhoaId(Long khoaId);
}
