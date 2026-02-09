package com.ecommerce.loyalty.entity;

/**
 * Status of point batches for expiration tracking
 * Maps to: ECOM-1039, ECOM-1040, ECOM-1041
 */
public enum PointBatchStatus {
    ACTIVE,
    EXPIRING_SOON,
    EXPIRING_TODAY,
    EXPIRED
}