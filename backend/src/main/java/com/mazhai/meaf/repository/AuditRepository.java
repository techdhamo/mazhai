package com.mazhai.meaf.repository;

import com.mazhai.meaf.entity.AuditMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditRepository extends JpaRepository<AuditMaster, Long> {
}
