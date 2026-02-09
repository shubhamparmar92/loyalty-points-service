package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.entity.PointBatch;
import com.ecommerce.loyalty.entity.PointBatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Repository for PointBatch entity
 */
@Repository
public interface PointBatchRepository extends JpaRepository<PointBatch, UUID> {
    
    List<PointBatch> findByUserUserIdAndStatus(UUID userId, PointBatchStatus status);
    
    @Query("SELECT pb FROM PointBatch pb WHERE pb.user.userId = :userId " +
           "AND pb.status = 'ACTIVE' AND pb.pointsRemaining > 0 " +
           "ORDER BY pb.earnedDate ASC")
    List<PointBatch> findActivePointBatchesByUserId(@Param("userId") UUID userId);
    
    @Query("SELECT pb FROM PointBatch pb WHERE pb.expirationDate <= :expirationDate " +
           "AND pb.status != 'EXPIRED' AND pb.pointsRemaining > 0")
    List<PointBatch> findExpiredBatches(@Param("expirationDate") LocalDateTime expirationDate);
    
    @Query("SELECT SUM(pb.pointsRemaining) FROM PointBatch pb " +
           "WHERE pb.user.userId = :userId AND pb.status = 'ACTIVE'")
    Integer calculateAvailableBalance(@Param("userId") UUID userId);
}