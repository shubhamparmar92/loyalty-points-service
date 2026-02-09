package com.ecommerce.loyalty.dto;

import lombok.*;

import java.math.BigDecimal;

/**
 * Response DTO for point conversion
 * Maps to: POST /loyalty/convert
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversionResponse {
    private Integer points;
    private BigDecimal discountAmount;
    private String currency;
    private Integer conversionRate;
}