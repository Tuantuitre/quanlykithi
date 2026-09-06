package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.PhongThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PhongThiRepository extends JpaRepository<PhongThi, Long> {
}
