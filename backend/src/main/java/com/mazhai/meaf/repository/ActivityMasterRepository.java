package com.mazhai.meaf.repository;

import com.mazhai.meaf.entity.ActivityMaster;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for ActivityMaster entities
 */
@Repository
public interface ActivityMasterRepository extends JpaRepository<ActivityMaster, String> {

    /**
     * Find activity by ID and active status
     */
    Optional<ActivityMaster> findByActivityIdAndIsActive(String activityId, Boolean isActive);

    /**
     * Find all active activities by category
     */
    List<ActivityMaster> findByActivityCategoryAndIsActiveOrderByActivityName(String activityCategory, Boolean isActive);

    /**
     * Find all active activities by entity type
     */
    List<ActivityMaster> findByEntityTypeAndIsActiveOrderByActivityName(String entityType, Boolean isActive);

    /**
     * Find all guest-accessible activities
     */
    List<ActivityMaster> findByIsGuestAccessibleAndIsActiveOrderByActivityCategory(Boolean isGuestAccessible, Boolean isActive);

    /**
     * Find activities requiring authentication
     */
    List<ActivityMaster> findByRequiresAuthenticationAndIsActiveOrderByActivityCategory(Boolean requiresAuthentication, Boolean isActive);

    /**
     * Check if activity type is valid and active
     */
    boolean existsByActivityIdAndIsActive(String activityId, Boolean isActive);

    /**
     * Get default risk score for activity
     */
    @Query("SELECT COALESCE(am.defaultRiskScore, 0) FROM ActivityMaster am WHERE am.activityId = :activityId AND am.isActive = true")
    Integer getRiskScoreByActivityId(@Param("activityId") String activityId);

    /**
     * Get activity description
     */
    @Query("SELECT am.activityDescription FROM ActivityMaster am WHERE am.activityId = :activityId AND am.isActive = true")
    Optional<String> getDescriptionByActivityId(@Param("activityId") String activityId);

    /**
     * Find all active activities
     */
    List<ActivityMaster> findByIsActiveOrderByActivityCategory(Boolean isActive);

    /**
     * Search activities by name or description
     */
    @Query("SELECT am FROM ActivityMaster am WHERE am.isActive = true AND " +
           "(LOWER(am.activityName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(am.activityDescription) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    List<ActivityMaster> searchActiveActivities(@Param("searchTerm") String searchTerm);
}
