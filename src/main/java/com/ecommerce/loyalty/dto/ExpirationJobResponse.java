package com.ecommerce.loyalty.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Response DTO for expiration job execution
 * Maps to: POST /admin/loyalty/expire-points
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpirationJobResponse {
    private String jobId;
    private LocalDateTime executionTimestamp;
    private Integer totalUsersProcessed;
    private Integer totalPointsExpired;
    private Integer notificationsSent;
    private String status;
    private Boolean dryRun;
    
    @Builder.Default
    private List<String> errors = new ArrayList<>();
}