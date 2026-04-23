package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.ZonedDateTime;

/**
 * User Risk Profile - User risk scoring and assessment
 */
@Entity
@Table(name = "user_risk_profile", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"user_id"}),
    indexes = {
        @Index(name = "idx_user_risk_profile_user_id", columnList = "user_id"),
        @Index(name = "idx_user_risk_profile_risk_level", columnList = "risk_level")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRiskProfile {

    @Id
    @Column(name = "risk_id", columnDefinition = "UUID")
    private String riskId;

    @Column(name = "user_id", nullable = false, columnDefinition = "UUID")
    private String userId;

    @Column(name = "overall_risk_score")
    private Double overallRiskScore;

    @Column(name = "security_risk_score")
    private Double securityRiskScore;

    @Column(name = "compliance_risk_score")
    private Double complianceRiskScore;

    @Column(name = "business_risk_score")
    private Double businessRiskScore;

    @Column(name = "risk_factors", columnDefinition = "JSONB")
    private String riskFactors;

    @Column(name = "risk_level", length = 20)
    private String riskLevel;

    @Column(name = "last_assessed")
    @UpdateTimestamp
    private ZonedDateTime lastAssessed;

    @Column(name = "assessment_method", length = 50)
    private String assessmentMethod;

    @Column(name = "assessor_id", columnDefinition = "UUID")
    private String assessorId;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
