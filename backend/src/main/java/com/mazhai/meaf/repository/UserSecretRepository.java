package com.mazhai.meaf.repository;

import com.mazhai.meaf.entity.UserSecret;
import com.mazhai.meaf.entity.UserMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for UserSecret entities
 */
@Repository
public interface UserSecretRepository extends JpaRepository<UserSecret, UUID> {

    /**
     * Find user secret by user ID
     */
    Optional<UserSecret> findByUserUserId(UUID userId);

    /**
     * Find user secret by email through user relationship
     */
    @Query("SELECT us FROM UserSecret us JOIN us.user u WHERE u.email = :email")
    Optional<UserSecret> findByUserEmail(@Param("email") String email);

    /**
     * Check if user secret exists for user ID
     */
    boolean existsByUserUserId(UUID userId);

    /**
     * Find users with failed login attempts exceeding threshold
     */
    @Query("SELECT us FROM UserSecret us WHERE us.failedLoginAttempts > :threshold")
    java.util.List<UserSecret> findUsersWithExcessiveFailedLogins(@Param("threshold") int threshold);

    /**
     * Find locked accounts
     */
    @Query("SELECT us FROM UserSecret us WHERE us.accountLockedUntil > CURRENT_TIMESTAMP")
    java.util.List<UserSecret> findLockedAccounts();

    /**
     * Find users with incomplete password encryption
     */
    @Query("SELECT us FROM UserSecret us WHERE us.encryptionStatus != 'COMPLETED'")
    java.util.List<UserSecret> findIncompleteEncryptions();
}
