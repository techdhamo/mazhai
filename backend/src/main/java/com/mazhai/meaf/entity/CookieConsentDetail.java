package com.mazhai.meaf.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.hibernate.annotations.CreationTimestamp;

import java.time.ZonedDateTime;

/**
 * Cookie Consent Detail - Category-level consent
 */
@Entity
@Table(name = "cookie_consent_detail", 
    uniqueConstraints = @UniqueConstraint(columnNames = {"consent_id", "cookie_category"}),
    indexes = {
        @Index(name = "idx_cookie_consent_detail_consent_id", columnList = "consent_id"),
        @Index(name = "idx_cookie_consent_detail_category", columnList = "cookie_category")
    })
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CookieConsentDetail {

    @Id
    @Column(name = "detail_id", columnDefinition = "UUID")
    private String detailId;

    @Column(name = "consent_id", nullable = false, columnDefinition = "UUID")
    private String consentId;

    @Column(name = "cookie_category", nullable = false, length = 50)
    private String cookieCategory;

    @Column(name = "is_allowed", nullable = false)
    private Boolean isAllowed;

    @Column(name = "consent_timestamp")
    @CreationTimestamp
    private ZonedDateTime consentTimestamp;
}
