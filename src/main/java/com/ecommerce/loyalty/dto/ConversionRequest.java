package com.ecommerce.loyalty.dto;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * Request DTO for point conversion
 * Maps to: POST /loyalty/convert
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversionRequest {
    
    @NotNull(message = "Points cannot be null")
    @Min(value = 0, message = "Points must be non-negative")
    @Max(value = 5000, message = "Maximum 5000 points can be converted")
    private Integer points;
}