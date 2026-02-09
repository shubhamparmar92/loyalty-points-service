package com.ecommerce.loyalty.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for point redemption
 * Maps to: POST /checkout/redeem-points
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionResponse {
    private UUID transactionId;
    private String orderId;
    private UUID userId;
    private Integer pointsRedeemed;
    private BigDecimal discountApplied;
    private BigDecimal cartSubtotal;
    private BigDecimal subtotalAfterDiscount;
    private BigDecimal shippingCost;
    private BigDecimal taxAmount;
    private BigDecimal finalTotal;
    private BigDecimal secondaryPaymentAmount;
    private String secondaryPaymentMethod;
    private Integer remainingPointBalance;
    private LocalDateTime timestamp;
    private String status;
}