package com.ecommerce.loyalty;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.entity.*;
import com.ecommerce.loyalty.exception.*;
import com.ecommerce.loyalty.repository.*;
import com.ecommerce.loyalty.service.LoyaltyService;
import com.ecommerce.loyalty.util.PointsCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LoyaltyService
 * Maps to test cases: TC-LR-001 through TC-LR-015
 */
@ExtendWith(MockitoExtension.class)
class LoyaltyServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PointBatchRepository pointBatchRepository;

    @Mock
    private PointTransactionRepository pointTransactionRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PointsCalculator pointsCalculator;

    @InjectMocks
    private LoyaltyService loyaltyService;

    private UUID testUserId;
    private User testUser;
    private List<PointBatch> testBatches;

    @BeforeEach
    void setUp() {
        testUserId = UUID.randomUUID();
        testUser = User.builder()
                .userId(testUserId)
                .email("test@example.com")
                .firstName("Test")
                .lastName("User")
                .active(true)
                .pointBatches(new ArrayList<>())
                .build();

        PointBatch batch1 = PointBatch.builder()
                .batchId(UUID.randomUUID())
                .user(testUser)
                .pointsEarned(1500)
                .pointsRemaining(1500)
                .earnedDate(LocalDateTime.now().minusMonths(6))
                .expirationDate(LocalDateTime.now().plusMonths(6))
                .status(PointBatchStatus.ACTIVE)
                .build();

        PointBatch batch2 = PointBatch.builder()
                .batchId(UUID.randomUUID())
                .user(testUser)
                .pointsEarned(2000)
                .pointsRemaining(2000)
                .earnedDate(LocalDateTime.now().minusMonths(3))
                .expirationDate(LocalDateTime.now().plusMonths(9))
                .status(PointBatchStatus.ACTIVE)
                .build();

        testBatches = Arrays.asList(batch1, batch2);
        testUser.setPointBatches(testBatches);
    }

    @Test
    @DisplayName("TC-LR-001: Verify user is eligible with >= 500 points")
    void testCheckEligibility_UserEligible() {
        // Given
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        // When
        EligibilityResponse response = loyaltyService.checkEligibility(testUserId);

        // Then
        assertThat(response.getUserId()).isEqualTo(testUserId);
        assertThat(response.getIsEligible()).isTrue();
        assertThat(response.getCurrentBalance()).isEqualTo(3500);
        assertThat(response.getMinimumRequired()).isEqualTo(500);
        assertThat(response.getReason()).contains("meets minimum");
    }

    @Test
    @DisplayName("TC-LR-002: Verify user is NOT eligible with < 500 points")
    void testCheckEligibility_UserNotEligible() {
        // Given
        testBatches.get(0).setPointsRemaining(200);
        testBatches.get(1).setPointsRemaining(250);
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        // When
        EligibilityResponse response = loyaltyService.checkEligibility(testUserId);

        // Then
        assertThat(response.getIsEligible()).isFalse();
        assertThat(response.getCurrentBalance()).isEqualTo(450);
        assertThat(response.getReason()).contains("Insufficient points");
    }

    @Test
    @DisplayName("TC-LR-003: Verify UserNotFoundException for non-existent user")
    void testCheckEligibility_UserNotFound() {
        // Given
        when(userRepository.findById(testUserId)).thenReturn(Optional.empty());

        // When/Then
        assertThatThrownBy(() -> loyaltyService.checkEligibility(testUserId))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    @DisplayName("TC-LR-004: Verify points to dollar conversion (100 points = $1.00)")
    void testConvertPoints() {
        // Given
        ConversionRequest request = ConversionRequest.builder()
                .points(1000)
                .build();
        when(pointsCalculator.convertPointsToCurrency(1000))
                .thenReturn(new BigDecimal("10.00"));

        // When
        ConversionResponse response = loyaltyService.convertPoints(request);

        // Then
        assertThat(response.getPoints()).isEqualTo(1000);
        assertThat(response.getDiscountAmount()).isEqualByComparingTo("10.00");
        assertThat(response.getCurrency()).isEqualTo("USD");
        assertThat(response.getConversionRate()).isEqualTo(100);
    }

    @Test
    @DisplayName("TC-LR-005: Verify maximum redemption limit (5,000 points)")
    void testValidateRedemption_MaximumLimit() {
        // Given
        RedemptionValidationRequest request = RedemptionValidationRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(6000) // Exceeds maximum
                .cartSubtotal(new BigDecimal("100.00"))
                .shippingCost(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("7.00"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        // When
        RedemptionValidationResponse response = loyaltyService.validateRedemption(request);

        // Then
        assertThat(response.getIsValid()).isFalse();
        assertThat(response.getValidationMessages())
                .anyMatch(msg -> msg.getCode().equals("EXCEEDS_MAXIMUM"));
    }

    @Test
    @DisplayName("TC-LR-006: Verify insufficient balance validation")
    void testValidateRedemption_InsufficientBalance() {
        // Given
        RedemptionValidationRequest request = RedemptionValidationRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(4000) // More than available 3500
                .cartSubtotal(new BigDecimal("50.00"))
                .shippingCost(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("3.85"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        // When
        RedemptionValidationResponse response = loyaltyService.validateRedemption(request);

        // Then
        assertThat(response.getIsValid()).isFalse();
        assertThat(response.getValidationMessages())
                .anyMatch(msg -> msg.getCode().equals("INSUFFICIENT_BALANCE"));
    }

    @Test
    @DisplayName("TC-LR-007: Verify minimum cart subtotal requirement ($20.00)")
    void testValidateRedemption_BelowMinimumCart() {
        // Given
        RedemptionValidationRequest request = RedemptionValidationRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(1000)
                .cartSubtotal(new BigDecimal("15.00")) // Below minimum
                .shippingCost(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("1.50"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));

        // When
        RedemptionValidationResponse response = loyaltyService.validateRedemption(request);

        // Then
        assertThat(response.getIsValid()).isFalse();
        assertThat(response.getValidationMessages())
                .anyMatch(msg -> msg.getCode().equals("CART_BELOW_MINIMUM"));
    }

    @Test
    @DisplayName("TC-LR-008: Verify valid redemption request")
    void testValidateRedemption_Valid() {
        // Given
        RedemptionValidationRequest request = RedemptionValidationRequest.builder()
                .userId(testUserId)
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("50.00"))
                .shippingCost(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("3.85"))
                .build();
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(pointsCalculator.convertPointsToCurrency(2000))
                .thenReturn(new BigDecimal("20.00"));

        // When
        RedemptionValidationResponse response = loyaltyService.validateRedemption(request);

        // Then
        assertThat(response.getIsValid()).isTrue();
        assertThat(response.getPointsToRedeem()).isEqualTo(2000);
        assertThat(response.getDiscountAmount()).isEqualByComparingTo("20.00");
        assertThat(response.getSubtotalAfterDiscount()).isEqualByComparingTo("30.00");
        assertThat(response.getFinalTotal()).isEqualByComparingTo("38.85");
        assertThat(response.getValidationMessages()).isEmpty();
    }

    @Test
    @DisplayName("TC-LR-009: Verify successful point redemption")
    void testRedeemPoints_Success() {
        // Given
        RedemptionRequest request = RedemptionRequest.builder()
                .userId(testUserId)
                .orderId("ORD-2026-001")
                .pointsToRedeem(2000)
                .cartSubtotal(new BigDecimal("50.00"))
                .shippingCost(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("3.85"))
                .secondaryPayment(SecondaryPayment.builder()
                        .method("CREDIT_CARD")
                        .amount(new BigDecimal("38.85"))
                        .build())
                .build();

        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(pointBatchRepository.findActivePointBatchesByUserId(testUserId))
                .thenReturn(testBatches);
        when(pointsCalculator.convertPointsToCurrency(2000))
                .thenReturn(new BigDecimal("20.00"));
        when(pointTransactionRepository.save(any(PointTransaction.class)))
                .thenAnswer(invocation -> {
                    PointTransaction tx = invocation.getArgument(0);
                    tx.setTransactionId(UUID.randomUUID());
                    return tx;
                });
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // When
        RedemptionResponse response = loyaltyService.redeemPoints(request);

        // Then
        assertThat(response.getOrderId()).isEqualTo("ORD-2026-001");
        assertThat(response.getPointsRedeemed()).isEqualTo(2000);
        assertThat(response.getDiscountApplied()).isEqualByComparingTo("20.00");
        assertThat(response.getStatus()).isEqualTo("COMPLETED");
        assertThat(response.getSecondaryPaymentMethod()).isEqualTo("CREDIT_CARD");

        verify(pointBatchRepository, times(1)).save(any(PointBatch.class));
        verify(pointTransactionRepository, times(1)).save(any(PointTransaction.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("TC-LR-010: Verify point refund on order cancellation")
    void testRefundPoints_Success() {
        // Given
        String orderId = "ORD-2026-001";
        Order order = Order.builder()
                .orderId(orderId)
                .userId(testUserId)
                .cartSubtotal(new BigDecimal("50.00"))
                .shippingCost(new BigDecimal("5.00"))
                .taxAmount(new BigDecimal("3.85"))
                .pointsRedeemed(2000)
                .pointsDiscount(new BigDecimal("20.00"))
                .finalTotal(new BigDecimal("38.85"))
                .status(Order.OrderStatus.CONFIRMED)
                .build();

        RefundRequest refundRequest = RefundRequest.builder()
                .reason("ORDER_CANCELED")
                .canceledBy("CUSTOMER")
                .cancellationTimestamp(LocalDateTime.now())
                .build();

        when(orderRepository.findByOrderIdAndPointsRedeemedIsNotNull(orderId))
                .thenReturn(Optional.of(order));
        when(pointTransactionRepository.findByOrderIdAndType(orderId, PointTransaction.TransactionType.REFUND))
                .thenReturn(Optional.empty());
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(pointBatchRepository.findActivePointBatchesByUserId(testUserId))
                .thenReturn(testBatches);
        when(pointTransactionRepository.save(any(PointTransaction.class)))
                .thenAnswer(invocation -> {
                    PointTransaction tx = invocation.getArgument(0);
                    tx.setTransactionId(UUID.randomUUID());
                    return tx;
                });

        // When
        RefundResponse response = loyaltyService.refundPoints(orderId, refundRequest);

        // Then
        assertThat(response.getOrderId()).isEqualTo(orderId);
        assertThat(response.getPointsRefunded()).isEqualTo(2000);
        assertThat(response.getStatus()).isEqualTo("COMPLETED");
        assertThat(response.getNotificationSent()).isTrue();

        verify(pointTransactionRepository, times(1)).save(any(PointTransaction.class));
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    @DisplayName("TC-LR-011: Verify RefundAlreadyProcessedException")
    void testRefundPoints_AlreadyProcessed() {
        // Given
        String orderId = "ORD-2026-001";
        Order order = Order.builder()
                .orderId(orderId)
                .userId(testUserId)
                .pointsRedeemed(2000)
                .build();

        PointTransaction existingRefund = PointTransaction.builder()
                .transactionId(UUID.randomUUID())
                .orderId(orderId)
                .type(PointTransaction.TransactionType.REFUND)
                .build();

        when(orderRepository.findByOrderIdAndPointsRedeemedIsNotNull(orderId))
                .thenReturn(Optional.of(order));
        when(pointTransactionRepository.findByOrderIdAndType(orderId, PointTransaction.TransactionType.REFUND))
                .thenReturn(Optional.of(existingRefund));

        RefundRequest refundRequest = RefundRequest.builder()
                .reason("ORDER_CANCELED")
                .canceledBy("CUSTOMER")
                .cancellationTimestamp(LocalDateTime.now())
                .build();

        // When/Then
        assertThatThrownBy(() -> loyaltyService.refundPoints(orderId, refundRequest))
                .isInstanceOf(RefundAlreadyProcessedException.class)
                .hasMessageContaining("already been refunded");
    }

    @Test
    @DisplayName("TC-LR-012: Verify point balance retrieval")
    void testGetPointBalance() {
        // Given
        when(userRepository.findById(testUserId)).thenReturn(Optional.of(testUser));
        when(pointTransactionRepository.calculateTotalRedeemed(testUserId)).thenReturn(1000);
        when(pointTransactionRepository.calculateTotalExpired(testUserId)).thenReturn(500);

        // When
        PointBalanceResponse response = loyaltyService.getPointBalance(testUserId);

        // Then
        assertThat(response.getUserId()).isEqualTo(testUserId);
        assertThat(response.getAvailableBalance()).isEqualTo(3500);
        assertThat(response.getTotalEarned()).isEqualTo(3500);
        assertThat(response.getTotalRedeemed()).isEqualTo(1000);
        assertThat(response.getTotalExpired()).isEqualTo(500);
    }
}