package com.ecommerce.loyalty.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for expiration details
 * Maps to: GET /users/{userId}/loyalty/expiration
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpirationResponse {
    private UUID userId;
    private Integer totalAvailablePoints;
    
    @Builder.Default
    private List<PointBatchDTO> pointBatches = new ArrayList<>();
    
    private Integer expiringIn30Days;
    private Integer expiringIn60Days;
    private Integer expiringIn90Days;
}