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
 * Cookie Master - Cookie definitions and configurations
 */
@Entity
@Table(name = "cookie_master", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"cookie_name"}),
    indexes = {
        @Index(name = "idx_cookie_master_name", columnList = "cookie_name"),
        @Index(name = "idx_cookie_master_category", columnList = "cookie_category"),
        @Index(name = "idx_cookie_master_domain", columnList = "domain")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookieMaster {

    @Id
    @Column(name = "cookie_id", columnDefinition = "UUID")
    private String cookieId;

    @Column(name = "cookie_name", nullable = false, unique = true, length = 100)
    private String cookieName;

    @Column(name = "cookie_category", nullable = false, length = 50)
    private String cookieCategory;

    @Column(name = "cookie_type", nullable = false, length = 20)
    private String cookieType;

    @Column(name = "domain", nullable = false, length = 255)
    private String domain;

    @Column(name = "path", length = 255)
    private String path;

    @Column(name = "max_age_seconds")
    private Integer maxAgeSeconds;

    @Column(name = "expires_after_days")
    private Integer expiresAfterDays;

    @Column(name = "same_site", length = 20)
    private String sameSite;

    @Column(name = "secure_flag")
    private Boolean secureFlag;

    @Column(name = "http_only_flag")
    private Boolean httpOnlyFlag;

    @Column(name = "description")
    private String description;

    @Column(name = "purpose", nullable = false, columnDefinition = "TEXT")
    private String purpose;

    @Column(name = "data_retention_days")
    private Integer dataRetentionDays;

    @Column(name = "third_party")
    private Boolean thirdParty;

    @Column(name = "third_party_domain", length = 255)
    private String thirdPartyDomain;

    @Column(name = "gdpr_compliant")
    private Boolean gdprCompliant;

    @Column(name = "created_at", nullable = false, updatable = false)
    @CreationTimestamp
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @UpdateTimestamp
    private ZonedDateTime updatedAt;
}
