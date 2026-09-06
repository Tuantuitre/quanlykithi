package com.truong.quanlykythi.repository;

import com.truong.quanlykythi.entity.MonThi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MonThiRepository extends JpaRepository<MonThi, Long> {
    boolean existsByMaMon(String maMon);
}
