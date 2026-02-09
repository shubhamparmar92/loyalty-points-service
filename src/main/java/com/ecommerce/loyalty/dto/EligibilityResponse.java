package com.ecommerce.loyalty.dto;

import lombok.*;

import java.util.UUID;

/**
 * Response DTO for eligibility check
 * Maps to: GET /users/{userId}/loyalty/eligibility
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EligibilityResponse {
    private UUID userId;
    private Boolean isEligible;
    private Integer currentBalance;
    private Integer minimumRequired;
    private String reason;
}