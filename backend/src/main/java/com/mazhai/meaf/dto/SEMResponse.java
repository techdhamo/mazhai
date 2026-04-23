package com.mazhai.meaf.dto;

import lombok.Data;
import lombok.Builder;

import java.util.Map;

/**
 * SEM (Signed Entitlement Manifest) Response DTO
 */
@Data
@Builder
public class SEMResponse {
    private boolean success;
    private String sem;
    private String version;
    private Long expiresIn;
    private Integer grantsCount;
    private String error;
}
