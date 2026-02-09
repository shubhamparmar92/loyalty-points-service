package com.ecommerce.loyalty.controller;

import com.ecommerce.loyalty.dto.*;
import com.ecommerce.loyalty.service.LoyaltyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for Loyalty Point operations
 * Implements all 8 endpoints from OpenAPI specification
 */
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
@Tag(name = "Loyalty Points API", description = "Smart Loyalty Point Redemption System")
@SecurityRequirement(name = "BearerAuth")
public class LoyaltyController {

    private final LoyaltyService loyaltyService;

    @GetMapping("/users/{userId}/loyalty/eligibility")
    @Operation(summary = "Check user eligibility for point redemption",
               description = "Validates if a user is eligible to redeem loyalty points (minimum 500 points required)")
    public ResponseEntity<EligibilityResponse> checkEligibility(@PathVariable UUID userId) {
        return ResponseEntity.ok(loyaltyService.checkEligibility(userId));
    }

    @GetMapping("/users/{userId}/loyalty/balance")
    @Operation(summary = "Get user's current loyalty point balance",
               description = "Retrieves the current available loyalty point balance for a user")
    public ResponseEntity<PointBalanceResponse> getPointBalance(
            @PathVariable UUID userId,
            @RequestParam(required = false, defaultValue = "false") Boolean includeExpired) {
        return ResponseEntity.ok(loyaltyService.getPointBalance(userId));
    }

    @PostMapping("/loyalty/convert")
    @Operation(summary = "Convert points to currency value",
               description = "Calculates the USD discount amount for a given number of loyalty points (100 points = $1.00)")
    public ResponseEntity<ConversionResponse> convertPoints(@Valid @RequestBody ConversionRequest request) {
        return ResponseEntity.ok(loyaltyService.convertPoints(request));
    }

    @PostMapping("/checkout/validate-redemption")
    @Operation(summary = "Validate point redemption request",
               description = "Validates a point redemption request before processing the order")
    public ResponseEntity<RedemptionValidationResponse> validateRedemption(
            @Valid @RequestBody RedemptionValidationRequest request) {
        return ResponseEntity.ok(loyaltyService.validateRedemption(request));
    }

    @PostMapping("/checkout/redeem-points")
    @Operation(summary = "Process point redemption during checkout",
               description = "Processes the redemption of loyalty points during checkout with partial payment support")
    public ResponseEntity<RedemptionResponse> redeemPoints(@Valid @RequestBody RedemptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(loyaltyService.redeemPoints(request));
    }

    @PostMapping("/orders/{orderId}/refund-points")
    @Operation(summary = "Refund points for a canceled order",
               description = "Automatically refunds loyalty points when an order is canceled (within 24 hours)")
    public ResponseEntity<RefundResponse> refundPoints(
            @PathVariable String orderId,
            @Valid @RequestBody RefundRequest request) {
        return ResponseEntity.ok(loyaltyService.refundPoints(orderId, request));
    }

    @GetMapping("/users/{userId}/loyalty/expiration")
    @Operation(summary = "Get point expiration details",
               description = "Retrieves details about points nearing expiration or already expired (12-month lifecycle)")
    public ResponseEntity<ExpirationResponse> getExpirationDetails(@PathVariable UUID userId) {
        return ResponseEntity.ok(loyaltyService.getExpirationDetails(userId));
    }

    @PostMapping("/admin/loyalty/expire-points")
    @Operation(summary = "Manually trigger point expiration job (Admin only)",
               description = "Triggers the batch job to expire points that are 12 months old")
    @SecurityRequirement(name = "AdminApiKey")
    public ResponseEntity<ExpirationJobResponse> expirePoints(
            @RequestParam(required = false, defaultValue = "false") Boolean dryRun) {
        return ResponseEntity.ok(loyaltyService.expirePoints(dryRun));
    }
}