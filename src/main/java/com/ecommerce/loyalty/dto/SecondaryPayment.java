package com.ecommerce.loyalty.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

/**
 * Secondary payment details for partial payment
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecondaryPayment {
    
    @NotBlank(message = "Payment method is required")
    private String method; // CREDIT_CARD, PAYPAL
    
    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.0", inclusive = true, message = "Payment amount must be non-negative")
    private BigDecimal amount;
    
    private String paymentToken;
}