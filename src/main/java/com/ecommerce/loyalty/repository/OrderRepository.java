package com.ecommerce.loyalty.repository;

import com.ecommerce.loyalty.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository for Order entity
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, String> {
    Optional<Order> findByOrderIdAndPointsRedeemedIsNotNull(String orderId);
}