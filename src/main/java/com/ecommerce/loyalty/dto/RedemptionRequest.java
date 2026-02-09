package com.ecommerce.loyalty.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request DTO for point redemption
 * Maps to: POST /checkout/redeem-points
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionRequest {
    
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotBlank(message = "Order ID is required")
    private String orderId;
    
    @NotNull(message = "Points to redeem is required")
    @Min(value = 500, message = "Minimum 500 points required for redemption")
    @Max(value = 5000, message = "Maximum 5000 points can be redeemed per transaction")
    private Integer pointsToRedeem;
    
    @NotNull(message = "Cart subtotal is required")
    @DecimalMin(value = "20.00", inclusive = true, message = "Cart subtotal must be at least $20.00")
    private BigDecimal cartSubtotal;
    
    @NotNull(message = "Shipping cost is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Shipping cost must be non-negative")
    private BigDecimal shippingCost;
    
    @NotNull(message = "Tax amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Tax amount must be non-negative")
    private BigDecimal taxAmount;
    
    private SecondaryPayment secondaryPayment;
}