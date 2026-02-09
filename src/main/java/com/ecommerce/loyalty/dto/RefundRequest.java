package com.ecommerce.loyalty.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Request DTO for point refund
 * Maps to: POST /orders/{orderId}/refund-points
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefundRequest {
    
    @NotBlank(message = "Reason is required")
    private String reason; // ORDER_CANCELED, PRODUCT_UNAVAILABLE, CUSTOMER_REQUEST, FRAUD_DETECTION
    
    @NotBlank(message = "Canceled by is required")
    private String canceledBy; // CUSTOMER, ADMIN, SYSTEM
    
    @NotNull(message = "Cancellation timestamp is required")
    private LocalDateTime cancellationTimestamp;
}