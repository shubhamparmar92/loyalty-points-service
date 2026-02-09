package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.entity.PointTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for PointTransaction entity
 */
@Repository
public interface PointTransactionRepository extends JpaRepository<PointTransaction, UUID> {
    
    Optional<PointTransaction> findByOrderIdAndType(String orderId, PointTransaction.TransactionType type);
    
    @Query("SELECT SUM(pt.points) FROM PointTransaction pt " +
           "WHERE pt.user.userId = :userId AND pt.type = 'REDEMPTION' " +
           "AND pt.status = 'COMPLETED'")
    Integer calculateTotalRedeemed(@Param("userId") UUID userId);
    
    @Query("SELECT SUM(pt.points) FROM PointTransaction pt " +
           "WHERE pt.user.userId = :userId AND pt.type = 'EXPIRATION'")
    Integer calculateTotalExpired(@Param("userId") UUID userId);
}