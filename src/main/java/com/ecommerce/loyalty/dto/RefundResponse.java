package com.ecommerce.loyalty.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for point refund
 * Maps to: POST /orders/{orderId}/refund-points
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundResponse {
    private UUID refundId;
    private String orderId;
    private UUID userId;
    private Integer pointsRefunded;
    private LocalDateTime refundTimestamp;
    private Integer newPointBalance;
    private String status;
    private Boolean notificationSent;
}