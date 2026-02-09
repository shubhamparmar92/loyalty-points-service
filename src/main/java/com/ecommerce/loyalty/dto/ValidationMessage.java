package com.ecommerce.loyalty.dto;

import lombok.*;

/**
 * Validation message for redemption validation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationMessage {
    private String code;
    private String message;
    private String severity;
}