package com.mazhai.meaf.repository;

import com.mazhai.meaf.dto.EntitlementRow;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for executing recursive CTE to generate SEM
 */
@Repository
public interface EntitlementRepository extends JpaRepository<com.mazhai.meaf.entity.UserMaster, UUID> {

    /**
     * Generate SEM using recursive CTE stored procedure
     */
    @Query(value = "SELECT * FROM generate_user_sem(:userId, :tierId)", nativeQuery = true)
    List<Object[]> generateUserSEM(@Param("userId") UUID userId, @Param("tierId") Integer tierId);

    /**
     * Check access using stored procedure
     */
    @Query(value = "SELECT check_access(:userId, :tierId, :path)", nativeQuery = true)
    Boolean checkAccess(
        @Param("userId") UUID userId,
        @Param("tierId") Integer tierId,
        @Param("path") String path
    );

    /**
     * Get attribute value using stored procedure
     */
    @Query(value = "SELECT get_attribute_value(:userId, :tierId, :attributePath)", nativeQuery = true)
    String getAttributeValue(
        @Param("userId") UUID userId,
        @Param("tierId") Integer tierId,
        @Param("attributePath") String attributePath
    );
}
