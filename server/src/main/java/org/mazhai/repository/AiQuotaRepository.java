package org.mazhai.repository;

import org.mazhai.model.AiQuota;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface AiQuotaRepository extends JpaRepository<AiQuota, UUID> {
}
