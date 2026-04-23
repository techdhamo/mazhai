package com.mazhai.meaf.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Entitlement Row from Recursive CTE
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntitlementRow {
    private String entitlementPath;
    private Boolean isEnabled;
    private Map<String, Object> attributeValue;
    private String source; // TIER, USER_OVERRIDE, DEFAULT
}
