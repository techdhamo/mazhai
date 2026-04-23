package com.mazhai.meaf.repository;

import com.mazhai.meaf.entity.TierMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for TierMaster entities
 */
@Repository
public interface TierMasterRepository extends JpaRepository<TierMaster, Integer> {

    /**
     * Find tier by tier_name
     */
    Optional<TierMaster> findByTierName(String tierName);

    /**
     * Check if tier exists by tier_name
     */
    boolean existsByTierName(String tierName);
}
