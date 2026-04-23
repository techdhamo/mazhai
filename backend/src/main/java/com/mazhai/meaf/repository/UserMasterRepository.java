package com.mazhai.meaf.repository;

import com.mazhai.meaf.entity.UserMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for UserMaster entities
 */
@Repository
public interface UserMasterRepository extends JpaRepository<UserMaster, UUID> {

    /**
     * Find user by email
     */
    Optional<UserMaster> findByEmail(String email);

    /**
     * Check if user exists by email
     */
    boolean existsByEmail(String email);

    /**
     * Find user by user ID
     */
    Optional<UserMaster> findByUserId(UUID userId);
}
