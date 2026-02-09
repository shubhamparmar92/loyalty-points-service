package com.ecommerce.loyalty.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO for redemption validation
 * Maps to: POST /checkout/validate-redemption
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedemptionValidationResponse {
    private Boolean isValid;
    private Integer pointsToRedeem;
    private BigDecimal discountAmount;
    private BigDecimal cartSubtotal;
    private BigDecimal subtotalAfterDiscount;
    private BigDecimal shippingCost;
    private BigDecimal taxAmount;
    private BigDecimal finalTotal;
    private Integer remainingBalance;
    
    @Builder.Default
    private List<ValidationMessage> validationMessages = new ArrayList<>();
}