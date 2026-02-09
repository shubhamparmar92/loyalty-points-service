package com.ecommerce.loyalty.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Point Batch Entity - Tracks points with 12-month expiration
 * Maps to: ECOM-1039, ECOM-1040, ECOM-1041, ECOM-1043
 */
@Entity
@Table(name = "point_batches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PointBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "batch_id", updatable = false, nullable = false)
    private UUID batchId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer pointsEarned;

    @Column(nullable = false)
    private Integer pointsRemaining;

    @Column(nullable = false)
    private LocalDateTime earnedDate;

    @Column(nullable = false)
    private LocalDateTime expirationDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private PointBatchStatus status = PointBatchStatus.ACTIVE;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (earnedDate == null) {
            earnedDate = LocalDateTime.now();
        }
        if (expirationDate == null) {
            expirationDate = earnedDate.plusMonths(12);
        }
        if (pointsRemaining == null) {
            pointsRemaining = pointsEarned;
        }
        updateStatus();
    }

    /**
     * Updates status based on days until expiration
     */
    public void updateStatus() {
        long daysUntilExpiration = ChronoUnit.DAYS.between(LocalDateTime.now(), expirationDate);
        
        if (daysUntilExpiration < 0 || pointsRemaining == 0) {
            status = PointBatchStatus.EXPIRED;
        } else if (daysUntilExpiration == 0) {
            status = PointBatchStatus.EXPIRING_TODAY;
        } else if (daysUntilExpiration <= 30) {
            status = PointBatchStatus.EXPIRING_SOON;
        } else {
            status = PointBatchStatus.ACTIVE;
        }
    }

    /**
     * Deducts points from this batch
     */
    public void deductPoints(int points) {
        if (points > pointsRemaining) {
            throw new IllegalArgumentException("Cannot deduct more points than remaining");
        }
        this.pointsRemaining -= points;
        updateStatus();
    }

    /**
     * Refunds points to this batch
     */
    public void refundPoints(int points) {
        if (pointsRemaining + points > pointsEarned) {
            throw new IllegalArgumentException("Cannot refund more points than originally earned");
        }
        this.pointsRemaining += points;
        updateStatus();
    }

    public long getDaysUntilExpiration() {
        return ChronoUnit.DAYS.between(LocalDateTime.now(), expirationDate);
    }
}