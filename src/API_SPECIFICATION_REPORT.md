# API Specification Report
## Smart Loyalty Point Redemption API

---

## Executive Summary

**Feature ID:** REQ-LR-2026  
**API Version:** 1.0.0  
**Specification Format:** OpenAPI 3.0.3  
**Total Endpoints:** 8  
**Status:** ✅ Complete

### Generated Artifacts

| File | Format | Description |
|------|--------|-------------|
| `loyalty-points-api-spec.yaml` | YAML | Complete OpenAPI 3.0.3 specification |
| `API_SPECIFICATION_REPORT.md` | Markdown | This comprehensive documentation |

---

## API Overview

The Smart Loyalty Point Redemption API enables registered users to redeem accumulated loyalty points during the e-commerce checkout process for discounts on their purchases.

### Key Capabilities

✅ **Eligibility Validation** - Check if users meet minimum point requirements  
✅ **Balance Management** - Retrieve current point balances and transaction history  
✅ **Point Conversion** - Convert loyalty points to USD discount amounts  
✅ **Redemption Processing** - Process point redemption with partial payment support  
✅ **Refund Handling** - Automatic point refunds on order cancellation  
✅ **Expiration Management** - Track and manage point expiration lifecycle  

---

## Endpoint Catalog

### 1. Check Redemption Eligibility

**Endpoint:** `GET /users/{userId}/loyalty/eligibility`  
**Tag:** Eligibility  
**Maps to:** ECOM-1002, ECOM-1003

**Purpose:** Validates if a user is eligible to redeem loyalty points based on authentication status and minimum balance requirements.

**Requirements:**
- User must be authenticated (Bearer token)
- Minimum 500 points required for eligibility

**Request Parameters:**
- `userId` (path, required) - UUID of the user

**Response Codes:**
- `200` - Eligibility check successful
- `401` - Unauthorized (invalid/missing token)
- `404` - User not found
- `500` - Internal server error

**Response Schema:**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "isEligible": true,
  "currentBalance": 2500,
  "minimumRequired": 500,
  "reason": "User meets minimum point requirement"
}
```

---

### 2. Get User Point Balance

**Endpoint:** `GET /users/{userId}/loyalty/balance`  
**Tag:** Points  
**Maps to:** ECOM-1014, ECOM-1015

**Purpose:** Retrieves the current available loyalty point balance for a user, excluding expired points.

**Request Parameters:**
- `userId` (path, required) - UUID of the user
- `includeExpired` (query, optional) - Boolean to include expired points (default: false)

**Response Codes:**
- `200` - Balance retrieved successfully
- `401` - Unauthorized
- `404` - User not found
- `500` - Internal server error

**Response Schema:**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "availableBalance": 3500,
  "totalEarned": 5000,
  "totalRedeemed": 1000,
  "totalExpired": 500,
  "expiringIn30Days": 200,
  "lastUpdated": "2026-02-09T14:30:00Z"
}
```

---

### 3. Convert Points to Currency

**Endpoint:** `POST /loyalty/convert`  
**Tag:** Points  
**Maps to:** ECOM-1006, ECOM-1007

**Purpose:** Calculates the USD discount amount for a given number of loyalty points.

**Conversion Rate:** 100 points = $1.00 USD

**Request Body:**
```json
{
  "points": 2500
}
```

**Response Codes:**
- `200` - Conversion calculated successfully
- `400` - Bad request (invalid point amount)
- `401` - Unauthorized
- `500` - Internal server error

**Response Schema:**
```json
{
  "points": 2500,
  "discountAmount": 25.00,
  "currency": "USD",
  "conversionRate": 100
}
```

---

### 4. Validate Redemption Request

**Endpoint:** `POST /checkout/validate-redemption`  
**Tag:** Redemption  
**Maps to:** ECOM-1010, ECOM-1014, ECOM-1018, ECOM-1035

**Purpose:** Validates a point redemption request before processing the order.

**Validation Rules:**
- ✅ User has sufficient point balance
- ✅ Redemption amount does not exceed 5,000 points ($50.00)
- ✅ Cart subtotal meets $20.00 minimum
- ✅ Points are only applied to product subtotal (not shipping/taxes)

**Request Body:**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "pointsToRedeem": 1500,
  "cartSubtotal": 45.00,
  "shippingCost": 5.00,
  "taxAmount": 3.50
}
```

**Response Codes:**
- `200` - Validation successful (includes validation results)
- `400` - Bad request
- `401` - Unauthorized
- `404` - User not found
- `500` - Internal server error

**Success Response:**
```json
{
  "isValid": true,
  "pointsToRedeem": 1500,
  "discountAmount": 15.00,
  "cartSubtotal": 45.00,
  "subtotalAfterDiscount": 30.00,
  "shippingCost": 5.00,
  "taxAmount": 3.50,
  "finalTotal": 38.50,
  "remainingBalance": 1000,
  "validationMessages": []
}
```

**Validation Error Codes:**
- `INSUFFICIENT_BALANCE` - User doesn't have enough points
- `EXCEEDS_MAXIMUM` - Redemption exceeds 5,000 point limit
- `CART_BELOW_MINIMUM` - Cart subtotal below $20.00
- `BELOW_MINIMUM_REDEMPTION` - Attempting to redeem less than 500 points

---

### 5. Process Point Redemption

**Endpoint:** `POST /checkout/redeem-points`  
**Tag:** Redemption  
**Maps to:** ECOM-1022, ECOM-1023, ECOM-1024, ECOM-1025

**Purpose:** Processes the redemption of loyalty points during checkout with support for partial payment via secondary payment methods.

**Transaction Guarantees:**
- ⚛️ **Atomic Operation** - Both point deduction and payment must succeed
- 🔄 **Automatic Rollback** - If payment fails, points are restored

**Supported Secondary Payment Methods:**
- Credit Card
- PayPal

**Request Body (Partial Payment Example):**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "orderId": "ORD-2026-001235",
  "pointsToRedeem": 2000,
  "cartSubtotal": 50.00,
  "shippingCost": 5.00,
  "taxAmount": 3.85,
  "secondaryPayment": {
    "method": "CREDIT_CARD",
    "amount": 38.85,
    "paymentToken": "tok_visa_4242424242424242"
  }
}
```

**Response Codes:**
- `201` - Redemption processed successfully
- `400` - Bad request
- `401` - Unauthorized
- `402` - Payment required (secondary payment failed)
- `404` - User not found
- `409` - Conflict (concurrent transaction detected)
- `500` - Internal server error

**Success Response:**
```json
{
  "transactionId": "TXN-2026-987654",
  "orderId": "ORD-2026-001234",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "pointsRedeemed": 3000,
  "discountApplied": 30.00,
  "cartSubtotal": 50.00,
  "subtotalAfterDiscount": 20.00,
  "shippingCost": 5.00,
  "taxAmount": 1.75,
  "finalTotal": 26.75,
  "secondaryPaymentAmount": 26.75,
  "secondaryPaymentMethod": "CREDIT_CARD",
  "remainingPointBalance": 1500,
  "timestamp": "2026-02-09T14:45:00Z",
  "status": "COMPLETED"
}
```

---

### 6. Refund Points for Canceled Order

**Endpoint:** `POST /orders/{orderId}/refund-points`  
**Tag:** Refunds  
**Maps to:** ECOM-1028, ECOM-1029, ECOM-1030

**Purpose:** Automatically refunds loyalty points when an order is canceled.

**SLA:** Refund processed within 24 hours of cancellation

**Request Parameters:**
- `orderId` (path, required) - Unique identifier of the canceled order

**Request Body:**
```json
{
  "reason": "ORDER_CANCELED",
  "canceledBy": "CUSTOMER",
  "cancellationTimestamp": "2026-02-09T15:00:00Z"
}
```

**Cancellation Reasons:**
- `ORDER_CANCELED` - General order cancellation
- `PRODUCT_UNAVAILABLE` - Product out of stock
- `CUSTOMER_REQUEST` - Customer-initiated cancellation
- `FRAUD_DETECTION` - Fraud prevention

**Response Codes:**
- `200` - Refund processed successfully
- `400` - Bad request
- `401` - Unauthorized
- `404` - Order not found or not eligible for refund
- `409` - Refund already processed
- `500` - Internal server error

**Success Response:**
```json
{
  "refundId": "REF-2026-555123",
  "orderId": "ORD-2026-001234",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "pointsRefunded": 3000,
  "refundTimestamp": "2026-02-09T15:05:00Z",
  "newPointBalance": 4500,
  "status": "COMPLETED",
  "notificationSent": true
}
```

---

### 7. Get Point Expiration Details

**Endpoint:** `GET /users/{userId}/loyalty/expiration`  
**Tag:** Expiration  
**Maps to:** ECOM-1039, ECOM-1040, ECOM-1043

**Purpose:** Retrieves details about points nearing expiration or already expired.

**Expiration Policy:** Points expire 12 months after they are earned

**Request Parameters:**
- `userId` (path, required) - UUID of the user

**Response Codes:**
- `200` - Expiration details retrieved successfully
- `401` - Unauthorized
- `404` - User not found
- `500` - Internal server error

**Response Schema:**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "totalAvailablePoints": 3500,
  "pointBatches": [
    {
      "batchId": "BATCH-2025-02-001",
      "pointsEarned": 1000,
      "earnedDate": "2025-02-09T10:00:00Z",
      "expirationDate": "2026-02-09T10:00:00Z",
      "daysUntilExpiration": 0,
      "status": "EXPIRING_TODAY"
    },
    {
      "batchId": "BATCH-2025-03-015",
      "pointsEarned": 1500,
      "earnedDate": "2025-03-15T14:30:00Z",
      "expirationDate": "2026-03-15T14:30:00Z",
      "daysUntilExpiration": 34,
      "status": "ACTIVE"
    }
  ],
  "expiringIn30Days": 1000,
  "expiringIn60Days": 1000,
  "expiringIn90Days": 1000
}
```

**Point Batch Statuses:**
- `ACTIVE` - Points are active and not expiring soon
- `EXPIRING_SOON` - Points expiring within 30 days
- `EXPIRING_TODAY` - Points expire today
- `EXPIRED` - Points have already expired

---

### 8. Manually Trigger Point Expiration Job (Admin)

**Endpoint:** `POST /admin/loyalty/expire-points`  
**Tag:** Expiration  
**Maps to:** ECOM-1041  
**Security:** Requires Admin API Key

**Purpose:** Manually triggers the batch job to expire points that are 12 months old. Normally runs automatically on a daily schedule.

**Request Body:**
```json
{
  "dryRun": false
}
```

**Response Codes:**
- `200` - Expiration job completed successfully
- `401` - Unauthorized
- `403` - Forbidden (admin access required)
- `500` - Internal server error

**Success Response:**
```json
{
  "jobId": "EXP-JOB-2026-02-09",
  "executionTimestamp": "2026-02-09T02:00:00Z",
  "totalUsersProcessed": 15420,
  "totalPointsExpired": 125000,
  "notificationsSent": 15420,
  "status": "COMPLETED",
  "dryRun": false
}
```

---

## Business Rules Implementation

### Functional Requirements Mapping

| Requirement | Rule | Implemented In |
|-------------|------|----------------|
| **F-01** | Eligibility: 500 point minimum | `GET /users/{userId}/loyalty/eligibility` |
| **F-02** | Conversion: 100 points = $1.00 USD | `POST /loyalty/convert` |
| **F-03** | Max redemption: 5,000 points ($50.00) | `POST /checkout/validate-redemption` |
| **F-04** | Balance validation | `POST /checkout/validate-redemption` |
| **F-05** | Cart minimum: $20.00 subtotal | `POST /checkout/validate-redemption` |
| **F-06** | Partial payment support | `POST /checkout/redeem-points` |
| **F-07** | 24-hour refund policy | `POST /orders/{orderId}/refund-points` |
| **BR-01** | No shipping/tax payment | `POST /checkout/validate-redemption` |
| **BR-02** | 12-month expiration | `GET /users/{userId}/loyalty/expiration` |
| **BR-03** | No earning on redemption | Implemented in order processing logic |

---

## Security Specifications

### Authentication

**Primary Method:** Bearer Token (JWT)

```http
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

**Required for all endpoints** except admin endpoints which also require:

**Admin Authentication:** API Key Header

```http
X-Admin-API-Key: admin_key_abc123xyz789
```

### Authorization Levels

| Endpoint | Auth Level | Notes |
|----------|------------|-------|
| Eligibility Check | User | Must match userId in token |
| Balance Retrieval | User | Must match userId in token |
| Point Conversion | User | Any authenticated user |
| Redemption Validation | User | Must match userId in request |
| Redeem Points | User | Must match userId in request |
| Refund Points | System/Admin | Triggered by order cancellation |
| Expiration Details | User | Must match userId in token |
| Expire Points Job | Admin | Requires admin API key |

---

## Data Models

### Core Schemas

#### EligibilityResponse
```yaml
type: object
required:
  - userId
  - isEligible
  - currentBalance
  - minimumRequired
properties:
  userId:
    type: string
    format: uuid
  isEligible:
    type: boolean
  currentBalance:
    type: integer
    minimum: 0
  minimumRequired:
    type: integer
    example: 500
  reason:
    type: string
```

#### PointBalanceResponse
```yaml
type: object
required:
  - userId
  - availableBalance
  - totalEarned
  - totalRedeemed
  - totalExpired
  - lastUpdated
properties:
  userId:
    type: string
    format: uuid
  availableBalance:
    type: integer
    minimum: 0
  totalEarned:
    type: integer
  totalRedeemed:
    type: integer
  totalExpired:
    type: integer
  expiringIn30Days:
    type: integer
  lastUpdated:
    type: string
    format: date-time
```

#### RedemptionRequest
```yaml
type: object
required:
  - userId
  - orderId
  - pointsToRedeem
  - cartSubtotal
  - shippingCost
  - taxAmount
properties:
  userId:
    type: string
    format: uuid
  orderId:
    type: string
  pointsToRedeem:
    type: integer
    minimum: 500
    maximum: 5000
  cartSubtotal:
    type: number
    format: float
    minimum: 20.00
  shippingCost:
    type: number
    format: float
  taxAmount:
    type: number
    format: float
  secondaryPayment:
    $ref: '#/components/schemas/SecondaryPayment'
```

#### SecondaryPayment
```yaml
type: object
required:
  - method
  - amount
properties:
  method:
    type: string
    enum: [CREDIT_CARD, PAYPAL]
  amount:
    type: number
    format: float
    minimum: 0
  paymentToken:
    type: string
```

---

## Error Handling

### Standard Error Response Format

```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human-readable error message",
    "timestamp": "2026-02-09T14:45:00Z",
    "details": {
      "additionalInfo": "value"
    }
  }
}
```

### HTTP Status Codes

| Code | Meaning | Usage |
|------|---------|-------|
| **200** | OK | Successful GET/POST operations |
| **201** | Created | Successful redemption transaction |
| **400** | Bad Request | Invalid request parameters |
| **401** | Unauthorized | Missing or invalid authentication |
| **402** | Payment Required | Secondary payment failed |
| **403** | Forbidden | Insufficient permissions (admin only) |
| **404** | Not Found | User or order not found |
| **409** | Conflict | Concurrent transaction or duplicate refund |
| **500** | Internal Server Error | Unexpected server error |

### Common Error Codes

| Error Code | HTTP Status | Description |
|------------|-------------|-------------|
| `UNAUTHORIZED` | 401 | Invalid or missing authentication token |
| `USER_NOT_FOUND` | 404 | User does not exist |
| `ORDER_NOT_FOUND` | 404 | Order does not exist or no points redeemed |
| `INSUFFICIENT_BALANCE` | 400 | User doesn't have enough points |
| `EXCEEDS_MAXIMUM` | 400 | Redemption exceeds 5,000 point limit |
| `CART_BELOW_MINIMUM` | 400 | Cart subtotal below $20.00 |
| `PAYMENT_FAILED` | 402 | Secondary payment method declined |
| `CONCURRENT_TRANSACTION` | 409 | Another transaction in progress |
| `REFUND_ALREADY_PROCESSED` | 409 | Points already refunded for this order |
| `FORBIDDEN` | 403 | Admin privileges required |
| `INTERNAL_SERVER_ERROR` | 500 | Unexpected server error |

---

## API Design Principles

### RESTful Standards

✅ **Resource-Based URLs**
- `/users/{userId}/loyalty/...` - User-specific resources
- `/checkout/...` - Checkout-related operations
- `/orders/{orderId}/...` - Order-specific operations
- `/admin/...` - Administrative operations

✅ **HTTP Method Semantics**
- `GET` - Retrieve resources (eligibility, balance, expiration)
- `POST` - Create or process resources (convert, validate, redeem, refund)

✅ **Plural Nouns for Collections**
- `/users` not `/user`
- `/orders` not `/order`

✅ **Kebab-Case for URLs**
- `/redeem-points` not `/redeemPoints`
- `/validate-redemption` not `/validateRedemption`

### API Versioning

**Strategy:** URL Path Versioning

```
https://api.ecommerce.example.com/v1/users/{userId}/loyalty/balance
```

**Benefits:**
- Clear version identification
- Easy to route and deprecate
- Supports multiple versions simultaneously

### Response Consistency

✅ **Consistent Field Naming**
- Use `camelCase` for JSON properties
- Use descriptive, unambiguous names
- Include units in field names where applicable (e.g., `daysUntilExpiration`)

✅ **Timestamps**
- Always use ISO 8601 format: `2026-02-09T14:45:00Z`
- Include timezone (UTC)

✅ **Currency Amounts**
- Use `number` type with `float` format
- Always include 2 decimal places for USD
- Example: `25.00` not `25`

---

## Integration Guidelines

### Client Implementation Steps

1. **Authentication**
   - Obtain JWT token from authentication service
   - Include token in `Authorization` header for all requests

2. **Check Eligibility**
   - Call `GET /users/{userId}/loyalty/eligibility`
   - Display "Redeem Points" option only if `isEligible: true`

3. **Display Balance**
   - Call `GET /users/{userId}/loyalty/balance`
   - Show available points and expiring points to user

4. **Calculate Discount**
   - Call `POST /loyalty/convert` with desired point amount
   - Display equivalent USD discount to user

5. **Validate Before Checkout**
   - Call `POST /checkout/validate-redemption`
   - Check `isValid` field and display any `validationMessages`

6. **Process Redemption**
   - Call `POST /checkout/redeem-points`
   - Handle partial payment if required
   - Display transaction confirmation

7. **Handle Cancellations**
   - Call `POST /orders/{orderId}/refund-points` when order is canceled
   - Notify user of point refund

### Error Handling Best Practices

```javascript
try {
  const response = await fetch('/checkout/redeem-points', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(redemptionRequest)
  });
  
  if (!response.ok) {
    const error = await response.json();
    
    switch (error.error.code) {
      case 'INSUFFICIENT_BALANCE':
        showError('You don\'t have enough points');
        break;
      case 'PAYMENT_FAILED':
        showError('Payment failed. Please try another payment method.');
        break;
      case 'CONCURRENT_TRANSACTION':
        showError('Another transaction is in progress. Please wait.');
        break;
      default:
        showError('An error occurred. Please try again.');
    }
    return;
  }
  
  const result = await response.json();
  showSuccess(`Successfully redeemed ${result.pointsRedeemed} points!`);
  
} catch (error) {
  showError('Network error. Please check your connection.');
}
```

---

## Testing Recommendations

### Unit Testing

**Conversion Logic (ECOM-1009)**
- Test 0 points → $0.00
- Test 100 points → $1.00
- Test 5000 points → $50.00
- Test 2537 points → $25.37 (decimal precision)

**Validation Logic (ECOM-1011, ECOM-1017, ECOM-1020)**
- Test insufficient balance scenarios
- Test maximum redemption (5000 points)
- Test minimum cart requirement ($20.00)
- Test edge cases (exactly 500 points, exactly $20.00)

### Integration Testing

**Partial Payment Flow (ECOM-1026)**
- Test points covering full amount
- Test points covering partial amount with credit card
- Test points covering partial amount with PayPal
- Test payment failure rollback
- Test concurrent transaction handling

**Refund Scenarios (ECOM-1033)**
- Test successful refund
- Test duplicate refund prevention
- Test refund timing (within 24 hours)
- Test notification delivery

### API Contract Testing

**Tools:** Postman, Swagger UI, Dredd

**Test Cases:**
- Validate all request/response schemas
- Test all HTTP status codes
- Verify error response formats
- Test authentication requirements
- Validate data type constraints

---

## Performance Considerations

### Caching Strategy

**Cacheable Endpoints:**
- `GET /users/{userId}/loyalty/balance` - Cache for 5 minutes
- `GET /users/{userId}/loyalty/expiration` - Cache for 1 hour

**Cache Invalidation:**
- Invalidate balance cache on redemption or refund
- Invalidate expiration cache on daily expiration job

### Rate Limiting

**Recommended Limits:**
- User endpoints: 100 requests/minute per user
- Admin endpoints: 1000 requests/minute
- Conversion endpoint: 200 requests/minute (higher for UI calculations)

### Database Optimization

**Indexes Required:**
- `users.userId` (primary key)
- `point_batches.userId` (foreign key)
- `point_batches.expirationDate` (for expiration queries)
- `transactions.orderId` (for refund lookups)
- `transactions.userId` (for balance calculations)

---

## Monitoring and Observability

### Key Metrics

**Business Metrics:**
- Total points redeemed per day
- Average redemption amount
- Partial payment rate
- Refund rate
- Expiration rate

**Technical Metrics:**
- API response time (p50, p95, p99)
- Error rate by endpoint
- Authentication failure rate
- Concurrent transaction conflicts
- Payment gateway success rate

### Logging Requirements

**Log All:**
- Redemption transactions (with transaction ID)
- Refund transactions (with refund ID)
- Validation failures (with reason codes)
- Payment failures (with gateway response)
- Expiration job executions

**Log Format:**
```json
{
  "timestamp": "2026-02-09T14:45:00Z",
  "level": "INFO",
  "service": "loyalty-api",
  "endpoint": "/checkout/redeem-points",
  "transactionId": "TXN-2026-987654",
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "pointsRedeemed": 3000,
  "status": "COMPLETED"
}
```

---

## Deployment Checklist

### Pre-Deployment

- [ ] OpenAPI specification validated with Swagger Editor
- [ ] All endpoints tested in staging environment
- [ ] Security review completed (authentication, authorization)
- [ ] Database migrations prepared (point_batches table)
- [ ] Payment gateway integration tested
- [ ] Notification system configured (email/in-app)
- [ ] Monitoring and alerting configured
- [ ] Rate limiting configured
- [ ] API documentation published

### Post-Deployment

- [ ] Smoke tests executed on production
- [ ] Monitoring dashboards verified
- [ ] Error tracking confirmed
- [ ] Load testing completed
- [ ] Rollback plan documented
- [ ] Team training completed
- [ ] Customer support documentation updated

---

## Changelog

### Version 1.0.0 (2026-02-09)

**Initial Release**

✅ **Implemented Features:**
- Eligibility checking (F-01)
- Point-to-currency conversion (F-02)
- Maximum redemption limits (F-03)
- Balance validation (F-04)
- Cart minimum validation (F-05)
- Partial payment support (F-06)
- Automatic refund processing (F-07)
- Shipping/tax exclusion (BR-01)
- 12-month expiration (BR-02)
- Earning restrictions (BR-03)

**Endpoints:**
- 8 total endpoints
- 5 user-facing endpoints
- 1 admin endpoint
- 2 internal/system endpoints

**Security:**
- Bearer token authentication
- Admin API key for privileged operations

---

## Support and Contact

**API Documentation:** https://api.ecommerce.example.com/docs  
**Support Email:** ecommerce-api@example.com  
**Slack Channel:** #loyalty-api-support  
**Issue Tracker:** JIRA Project ECOM

---

## Appendix

### A. Complete Jira Mapping

| Jira Issue | API Endpoint | Component |
|------------|--------------|----------|
| ECOM-1002 | GET /users/{userId}/loyalty/eligibility | Eligibility check |
| ECOM-1003 | GET /users/{userId}/loyalty/eligibility | API endpoint |
| ECOM-1006 | POST /loyalty/convert | Conversion logic |
| ECOM-1007 | POST /loyalty/convert | Conversion utility |
| ECOM-1010 | POST /checkout/validate-redemption | Max limit validation |
| ECOM-1014 | GET /users/{userId}/loyalty/balance | Balance validation |
| ECOM-1015 | GET /users/{userId}/loyalty/balance | Balance API |
| ECOM-1018 | POST /checkout/validate-redemption | Cart minimum |
| ECOM-1022 | POST /checkout/redeem-points | Partial payment |
| ECOM-1023 | POST /checkout/redeem-points | Balance calculation |
| ECOM-1024 | POST /checkout/redeem-points | Payment integration |
| ECOM-1025 | POST /checkout/redeem-points | Atomic transaction |
| ECOM-1028 | POST /orders/{orderId}/refund-points | Refund processing |
| ECOM-1029 | POST /orders/{orderId}/refund-points | Event listener |
| ECOM-1030 | POST /orders/{orderId}/refund-points | Refund logic |
| ECOM-1035 | POST /checkout/validate-redemption | Shipping/tax exclusion |
| ECOM-1039 | GET /users/{userId}/loyalty/expiration | Expiration tracking |
| ECOM-1040 | GET /users/{userId}/loyalty/expiration | Database schema |
| ECOM-1041 | POST /admin/loyalty/expire-points | Expiration job |
| ECOM-1043 | GET /users/{userId}/loyalty/balance | Expired point exclusion |

### B. Sample API Workflow

**Complete Redemption Flow:**

```
1. User Login
   ↓
2. GET /users/{userId}/loyalty/eligibility
   → isEligible: true, currentBalance: 3500
   ↓
3. GET /users/{userId}/loyalty/balance
   → availableBalance: 3500, expiringIn30Days: 500
   ↓
4. User adds items to cart (subtotal: $45.00)
   ↓
5. User selects "Redeem 2000 points"
   ↓
6. POST /loyalty/convert {points: 2000}
   → discountAmount: $20.00
   ↓
7. POST /checkout/validate-redemption
   → isValid: true, finalTotal: $30.50
   ↓
8. POST /checkout/redeem-points
   → status: COMPLETED, transactionId: TXN-2026-987654
   ↓
9. Order Confirmation
   → Points redeemed: 2000, New balance: 1500
```

### C. OpenAPI Specification File

**Location:** `/src/loyalty-points-api-spec.yaml`

**Usage:**
```bash
# Validate specification
swagger-cli validate loyalty-points-api-spec.yaml

# Generate documentation
redoc-cli bundle loyalty-points-api-spec.yaml

# Import to Postman
postman import loyalty-points-api-spec.yaml
```

---

**Report Generated:** 2026-02-09  
**Generated By:** API-Spec-Architect  
**Specification Version:** 1.0.0  
**Status:** ✅ Complete and Ready for Implementation
