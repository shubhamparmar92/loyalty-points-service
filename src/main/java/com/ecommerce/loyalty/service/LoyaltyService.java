package com.ecommerce.loyalty.service;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.entity.*;
import com.ecommerce.loyalty.exception.*;
import com.ecommerce.loyalty.repository.*;
import com.ecommerce.loyalty.util.PointsCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core service for loyalty point operations
 * Maps to: All ECOM-* requirements
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LoyaltyService {

    private final UserRepository userRepository;
    private final PointBatchRepository pointBatchRepository;
    private final PointTransactionRepository pointTransactionRepository;
    private final OrderRepository orderRepository;
    private final PointsCalculator pointsCalculator;

    private static final int MINIMUM_REDEMPTION_POINTS = 500;
    private static final int MAXIMUM_REDEMPTION_POINTS = 5000;
    private static final BigDecimal MINIMUM_CART_SUBTOTAL = new BigDecimal("20.00");

    /**
     * Check user eligibility for point redemption
     * Maps to: GET /users/{userId}/loyalty/eligibility
     */
    public EligibilityResponse checkEligibility(UUID userId) {
        log.info("Checking eligibility for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        int currentBalance = user.getAvailableBalance();
        boolean isEligible = user.isEligibleForRedemption();
        
        String reason = isEligible 
            ? "User meets minimum point requirement"
            : currentBalance < MINIMUM_REDEMPTION_POINTS
                ? String.format("Insufficient points. Minimum %d points required.", MINIMUM_REDEMPTION_POINTS)
                : "User account is not active";

        return EligibilityResponse.builder()
                .userId(userId)
                .isEligible(isEligible)
                .currentBalance(currentBalance)
                .minimumRequired(MINIMUM_REDEMPTION_POINTS)
                .reason(reason)
                .build();
    }

    /**
     * Get user's point balance
     * Maps to: GET /users/{userId}/loyalty/balance
     */
    public PointBalanceResponse getPointBalance(UUID userId) {
        log.info("Fetching point balance for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        int availableBalance = user.getAvailableBalance();
        int totalEarned = user.getPointBatches().stream()
                .mapToInt(PointBatch::getPointsEarned)
                .sum();
        
        Integer totalRedeemed = pointTransactionRepository.calculateTotalRedeemed(userId);
        Integer totalExpired = pointTransactionRepository.calculateTotalExpired(userId);
        
        int expiringIn30Days = user.getPointBatches().stream()
                .filter(batch -> batch.getStatus() == PointBatchStatus.ACTIVE)
                .filter(batch -> batch.getDaysUntilExpiration() <= 30)
                .mapToInt(PointBatch::getPointsRemaining)
                .sum();

        return PointBalanceResponse.builder()
                .userId(userId)
                .availableBalance(availableBalance)
                .totalEarned(totalEarned)
                .totalRedeemed(totalRedeemed != null ? totalRedeemed : 0)
                .totalExpired(totalExpired != null ? totalExpired : 0)
                .expiringIn30Days(expiringIn30Days)
                .lastUpdated(LocalDateTime.now())
                .build();
    }

    /**
     * Convert points to currency
     * Maps to: POST /loyalty/convert
     */
    public ConversionResponse convertPoints(ConversionRequest request) {
        log.info("Converting {} points to currency", request.getPoints());
        
        BigDecimal discountAmount = pointsCalculator.convertPointsToCurrency(request.getPoints());

        return ConversionResponse.builder()
                .points(request.getPoints())
                .discountAmount(discountAmount)
                .currency("USD")
                .conversionRate(PointsCalculator.CONVERSION_RATE)
                .build();
    }

    /**
     * Validate redemption request
     * Maps to: POST /checkout/validate-redemption
     */
    public RedemptionValidationResponse validateRedemption(RedemptionValidationRequest request) {
        log.info("Validating redemption for user: {}, points: {}", 
                request.getUserId(), request.getPointsToRedeem());
        
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.getUserId()));

        List<ValidationMessage> messages = new ArrayList<>();
        boolean isValid = true;

        // Validate sufficient balance
        int availableBalance = user.getAvailableBalance();
        if (request.getPointsToRedeem() > availableBalance) {
            messages.add(ValidationMessage.builder()
                    .code("INSUFFICIENT_BALANCE")
                    .message(String.format("Insufficient points. You have %,d points but attempted to redeem %,d.",
                            availableBalance, request.getPointsToRedeem()))
                    .severity("ERROR")
                    .build());
            isValid = false;
        }

        // Validate maximum redemption
        if (request.getPointsToRedeem() > MAXIMUM_REDEMPTION_POINTS) {
            messages.add(ValidationMessage.builder()
                    .code("EXCEEDS_MAXIMUM")
                    .message(String.format("Maximum redemption is %,d points ($%.2f) per transaction.",
                            MAXIMUM_REDEMPTION_POINTS, 
                            pointsCalculator.convertPointsToCurrency(MAXIMUM_REDEMPTION_POINTS)))
                    .severity("ERROR")
                    .build());
            isValid = false;
        }

        // Validate minimum cart subtotal
        if (request.getCartSubtotal().compareTo(MINIMUM_CART_SUBTOTAL) < 0) {
            messages.add(ValidationMessage.builder()
                    .code("CART_BELOW_MINIMUM")
                    .message(String.format("Cart subtotal must be at least $%.2f to redeem points. Current subtotal: $%.2f.",
                            MINIMUM_CART_SUBTOTAL, request.getCartSubtotal()))
                    .severity("ERROR")
                    .build());
            isValid = false;
        }

        // Calculate amounts
        BigDecimal discountAmount = isValid 
                ? pointsCalculator.convertPointsToCurrency(request.getPointsToRedeem())
                : BigDecimal.ZERO;
        
        BigDecimal subtotalAfterDiscount = request.getCartSubtotal().subtract(discountAmount);
        if (subtotalAfterDiscount.compareTo(BigDecimal.ZERO) < 0) {
            subtotalAfterDiscount = BigDecimal.ZERO;
        }
        
        BigDecimal finalTotal = subtotalAfterDiscount
                .add(request.getShippingCost())
                .add(request.getTaxAmount());
        
        int remainingBalance = availableBalance - (isValid ? request.getPointsToRedeem() : 0);

        return RedemptionValidationResponse.builder()
                .isValid(isValid)
                .pointsToRedeem(request.getPointsToRedeem())
                .discountAmount(discountAmount)
                .cartSubtotal(request.getCartSubtotal())
                .subtotalAfterDiscount(subtotalAfterDiscount)
                .shippingCost(request.getShippingCost())
                .taxAmount(request.getTaxAmount())
                .finalTotal(finalTotal)
                .remainingBalance(remainingBalance)
                .validationMessages(messages)
                .build();
    }

    /**
     * Process point redemption
     * Maps to: POST /checkout/redeem-points
     */
    @Transactional
    public RedemptionResponse redeemPoints(RedemptionRequest request) {
        log.info("Processing redemption for user: {}, order: {}, points: {}",
                request.getUserId(), request.getOrderId(), request.getPointsToRedeem());
        
        // Validate first
        RedemptionValidationRequest validationRequest = RedemptionValidationRequest.builder()
                .userId(request.getUserId())
                .pointsToRedeem(request.getPointsToRedeem())
                .cartSubtotal(request.getCartSubtotal())
                .shippingCost(request.getShippingCost())
                .taxAmount(request.getTaxAmount())
                .build();
        
        RedemptionValidationResponse validation = validateRedemption(validationRequest);
        if (!validation.getIsValid()) {
            throw new InvalidRedemptionException(
                    "Redemption validation failed: " + validation.getValidationMessages());
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.getUserId()));

        // Deduct points using FIFO (oldest batches first)
        int pointsToDeduct = request.getPointsToRedeem();
        List<PointBatch> activeBatches = pointBatchRepository.findActivePointBatchesByUserId(request.getUserId());
        
        for (PointBatch batch : activeBatches) {
            if (pointsToDeduct <= 0) break;
            
            int deduction = Math.min(pointsToDeduct, batch.getPointsRemaining());
            batch.deductPoints(deduction);
            pointsToDeduct -= deduction;
            pointBatchRepository.save(batch);
        }

        if (pointsToDeduct > 0) {
            throw new InsufficientPointsException("Insufficient points after deduction");
        }

        // Create transaction record
        BigDecimal discountAmount = pointsCalculator.convertPointsToCurrency(request.getPointsToRedeem());
        
        PointTransaction transaction = PointTransaction.builder()
                .user(user)
                .orderId(request.getOrderId())
                .type(PointTransaction.TransactionType.REDEMPTION)
                .points(request.getPointsToRedeem())
                .discountAmount(discountAmount)
                .status(PointTransaction.TransactionStatus.COMPLETED)
                .notes("Points redeemed during checkout")
                .build();
        
        transaction = pointTransactionRepository.save(transaction);

        // Create order record
        BigDecimal subtotalAfterDiscount = request.getCartSubtotal().subtract(discountAmount);
        if (subtotalAfterDiscount.compareTo(BigDecimal.ZERO) < 0) {
            subtotalAfterDiscount = BigDecimal.ZERO;
        }
        
        BigDecimal finalTotal = subtotalAfterDiscount
                .add(request.getShippingCost())
                .add(request.getTaxAmount());
        
        Order order = Order.builder()
                .orderId(request.getOrderId())
                .userId(request.getUserId())
                .cartSubtotal(request.getCartSubtotal())
                .shippingCost(request.getShippingCost())
                .taxAmount(request.getTaxAmount())
                .pointsDiscount(discountAmount)
                .pointsRedeemed(request.getPointsToRedeem())
                .finalTotal(finalTotal)
                .status(Order.OrderStatus.CONFIRMED)
                .build();
        
        if (request.getSecondaryPayment() != null) {
            order.setSecondaryPaymentMethod(request.getSecondaryPayment().getMethod());
            order.setSecondaryPaymentAmount(request.getSecondaryPayment().getAmount());
        }
        
        orderRepository.save(order);

        return RedemptionResponse.builder()
                .transactionId(transaction.getTransactionId())
                .orderId(request.getOrderId())
                .userId(request.getUserId())
                .pointsRedeemed(request.getPointsToRedeem())
                .discountApplied(discountAmount)
                .cartSubtotal(request.getCartSubtotal())
                .subtotalAfterDiscount(subtotalAfterDiscount)
                .shippingCost(request.getShippingCost())
                .taxAmount(request.getTaxAmount())
                .finalTotal(finalTotal)
                .secondaryPaymentAmount(request.getSecondaryPayment() != null 
                        ? request.getSecondaryPayment().getAmount() : null)
                .secondaryPaymentMethod(request.getSecondaryPayment() != null 
                        ? request.getSecondaryPayment().getMethod() : "NONE")
                .remainingPointBalance(user.getAvailableBalance())
                .timestamp(LocalDateTime.now())
                .status("COMPLETED")
                .build();
    }

    /**
     * Refund points for canceled order
     * Maps to: POST /orders/{orderId}/refund-points
     */
    @Transactional
    public RefundResponse refundPoints(String orderId, RefundRequest request) {
        log.info("Processing refund for order: {}", orderId);
        
        // Find order with points redeemed
        Order order = orderRepository.findByOrderIdAndPointsRedeemedIsNotNull(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found or no points were redeemed: " + orderId));

        // Check if already refunded
        Optional<PointTransaction> existingRefund = pointTransactionRepository
                .findByOrderIdAndType(orderId, PointTransaction.TransactionType.REFUND);
        
        if (existingRefund.isPresent()) {
            throw new RefundAlreadyProcessedException(
                    "Points have already been refunded for this order");
        }

        User user = userRepository.findById(order.getUserId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + order.getUserId()));

        // Refund points to the most recent active batch or create new batch
        List<PointBatch> activeBatches = pointBatchRepository.findActivePointBatchesByUserId(order.getUserId());
        
        if (!activeBatches.isEmpty()) {
            // Refund to most recent batch
            PointBatch latestBatch = activeBatches.get(activeBatches.size() - 1);
            latestBatch.refundPoints(order.getPointsRedeemed());
            pointBatchRepository.save(latestBatch);
        } else {
            // Create new batch for refunded points
            PointBatch newBatch = PointBatch.builder()
                    .user(user)
                    .pointsEarned(order.getPointsRedeemed())
                    .pointsRemaining(order.getPointsRedeemed())
                    .earnedDate(LocalDateTime.now())
                    .expirationDate(LocalDateTime.now().plusMonths(12))
                    .status(PointBatchStatus.ACTIVE)
                    .build();
            pointBatchRepository.save(newBatch);
        }

        // Create refund transaction
        PointTransaction refundTransaction = PointTransaction.builder()
                .user(user)
                .orderId(orderId)
                .type(PointTransaction.TransactionType.REFUND)
                .points(order.getPointsRedeemed())
                .discountAmount(order.getPointsDiscount())
                .status(PointTransaction.TransactionStatus.COMPLETED)
                .notes(String.format("Refund - Reason: %s, Canceled by: %s",
                        request.getReason(), request.getCanceledBy()))
                .build();
        
        refundTransaction = pointTransactionRepository.save(refundTransaction);

        // Update order status
        order.setStatus(Order.OrderStatus.CANCELED);
        orderRepository.save(order);

        return RefundResponse.builder()
                .refundId(refundTransaction.getTransactionId())
                .orderId(orderId)
                .userId(order.getUserId())
                .pointsRefunded(order.getPointsRedeemed())
                .refundTimestamp(LocalDateTime.now())
                .newPointBalance(user.getAvailableBalance())
                .status("COMPLETED")
                .notificationSent(true)
                .build();
    }

    /**
     * Get expiration details
     * Maps to: GET /users/{userId}/loyalty/expiration
     */
    public ExpirationResponse getExpirationDetails(UUID userId) {
        log.info("Fetching expiration details for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));

        List<PointBatchDTO> batchDTOs = user.getPointBatches().stream()
                .filter(batch -> batch.getPointsRemaining() > 0)
                .map(batch -> {
                    batch.updateStatus();
                    return PointBatchDTO.builder()
                            .batchId(batch.getBatchId())
                            .pointsEarned(batch.getPointsRemaining())
                            .earnedDate(batch.getEarnedDate())
                            .expirationDate(batch.getExpirationDate())
                            .daysUntilExpiration(batch.getDaysUntilExpiration())
                            .status(batch.getStatus().name())
                            .build();
                })
                .collect(Collectors.toList());

        int expiringIn30Days = (int) batchDTOs.stream()
                .filter(b -> b.getDaysUntilExpiration() <= 30 && b.getDaysUntilExpiration() > 0)
                .mapToInt(PointBatchDTO::getPointsEarned)
                .sum();
        
        int expiringIn60Days = (int) batchDTOs.stream()
                .filter(b -> b.getDaysUntilExpiration() <= 60 && b.getDaysUntilExpiration() > 30)
                .mapToInt(PointBatchDTO::getPointsEarned)
                .sum();
        
        int expiringIn90Days = (int) batchDTOs.stream()
                .filter(b -> b.getDaysUntilExpiration() <= 90 && b.getDaysUntilExpiration() > 60)
                .mapToInt(PointBatchDTO::getPointsEarned)
                .sum();

        return ExpirationResponse.builder()
                .userId(userId)
                .totalAvailablePoints(user.getAvailableBalance())
                .pointBatches(batchDTOs)
                .expiringIn30Days(expiringIn30Days)
                .expiringIn60Days(expiringIn60Days)
                .expiringIn90Days(expiringIn90Days)
                .build();
    }

    /**
     * Expire points (batch job)
     * Maps to: POST /admin/loyalty/expire-points
     */
    @Transactional
    public ExpirationJobResponse expirePoints(boolean dryRun) {
        log.info("Running expiration job (dryRun: {})", dryRun);
        
        String jobId = "EXP-JOB-" + LocalDateTime.now().toString();
        List<PointBatch> expiredBatches = pointBatchRepository
                .findExpiredBatches(LocalDateTime.now());
        
        int totalUsersProcessed = 0;
        int totalPointsExpired = 0;
        int notificationsSent = 0;
        List<String> errors = new ArrayList<>();
        
        Set<UUID> processedUsers = new HashSet<>();
        
        for (PointBatch batch : expiredBatches) {
            try {
                if (!dryRun) {
                    int pointsToExpire = batch.getPointsRemaining();
                    
                    // Create expiration transaction
                    PointTransaction expirationTx = PointTransaction.builder()
                            .user(batch.getUser())
                            .orderId("EXPIRATION-" + batch.getBatchId())
                            .type(PointTransaction.TransactionType.EXPIRATION)
                            .points(pointsToExpire)
                            .discountAmount(BigDecimal.ZERO)
                            .status(PointTransaction.TransactionStatus.COMPLETED)
                            .notes("Points expired after 12 months")
                            .build();
                    
                    pointTransactionRepository.save(expirationTx);
                    
                    // Mark batch as expired
                    batch.setPointsRemaining(0);
                    batch.setStatus(PointBatchStatus.EXPIRED);
                    pointBatchRepository.save(batch);
                    
                    totalPointsExpired += pointsToExpire;
                }
                
                if (processedUsers.add(batch.getUser().getUserId())) {
                    totalUsersProcessed++;
                    notificationsSent++;
                }
            } catch (Exception e) {
                log.error("Error expiring batch: {}", batch.getBatchId(), e);
                errors.add("Batch " + batch.getBatchId() + ": " + e.getMessage());
            }
        }

        return ExpirationJobResponse.builder()
                .jobId(jobId)
                .executionTimestamp(LocalDateTime.now())
                .totalUsersProcessed(totalUsersProcessed)
                .totalPointsExpired(totalPointsExpired)
                .notificationsSent(notificationsSent)
                .status(errors.isEmpty() ? "COMPLETED" : "PARTIAL")
                .dryRun(dryRun)
                .errors(errors)
                .build();
    }
}