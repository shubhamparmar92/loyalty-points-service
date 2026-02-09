package com.ecommerce.loyalty.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * DTO for point batch information
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointBatchDTO {
    private UUID batchId;
    private Integer pointsEarned;
    private LocalDateTime earnedDate;
    private LocalDateTime expirationDate;
    private Long daysUntilExpiration;
    private String status;
}