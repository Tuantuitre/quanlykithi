package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.LichSuImport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LichSuImportRepository extends JpaRepository<LichSuImport, Long> {
}
