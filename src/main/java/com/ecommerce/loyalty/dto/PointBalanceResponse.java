package com.ecommerce.loyalty.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for point balance
 * Maps to: GET /users/{userId}/loyalty/balance
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointBalanceResponse {
    private UUID userId;
    private Integer availableBalance;
    private Integer totalEarned;
    private Integer totalRedeemed;
    private Integer totalExpired;
    private Integer expiringIn30Days;
    private LocalDateTime lastUpdated;
}