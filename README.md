# Smart Loyalty Point Redemption Service

**Feature ID:** REQ-LR-2026  
**Version:** 1.0.0  
**Framework:** Spring Boot 3.2.2  
**Java Version:** 17

---

## 📋 Overview

This is a production-ready Spring Boot microservice implementing the **Smart Loyalty Point Redemption** feature for an e-commerce platform. The service enables registered users to redeem accumulated loyalty points during checkout for discounts on their purchases.

### Key Features

✅ **Point Eligibility Validation** - Minimum 500 points required  
✅ **Point-to-Currency Conversion** - 100 points = $1.00 USD  
✅ **Balance Validation** - Real-time balance checks  
✅ **Redemption Limits** - Maximum 5,000 points ($50.00) per transaction  
✅ **Partial Payment Support** - Credit Card/PayPal integration  
✅ **Automatic Refunds** - Points refunded within 24 hours on cancellation  
✅ **Point Expiration** - 12-month lifecycle management  
✅ **Transaction Safety** - Atomic operations with rollback support

---

## 🏗️ Architecture

### Technology Stack

- **Framework:** Spring Boot 3.2.2
- **Language:** Java 17
- **Database:** H2 (Development), PostgreSQL (Production-ready)
- **Security:** Spring Security with JWT support
- **Documentation:** OpenAPI 3.0 / Swagger UI
- **Build Tool:** Maven
- **Testing:** JUnit 5, Mockito, REST Assured

### Project Structure

```
src/
├── main/
│   ├── java/com/ecommerce/loyalty/
│   │   ├── LoyaltyPointsApplication.java
│   │   ├── controller/
│   │   │   └── LoyaltyController.java
│   │   ├── service/
│   │   │   └── LoyaltyService.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── PointBatchRepository.java
│   │   │   ├── PointTransactionRepository.java
│   │   │   └── OrderRepository.java
│   │   ├── entity/
│   │   │   ├── User.java
│   │   │   ├── PointBatch.java
│   │   │   ├── PointTransaction.java
│   │   │   └── Order.java
│   │   ├── dto/
│   │   │   ├── EligibilityResponse.java
│   │   │   ├── PointBalanceResponse.java
│   │   │   ├── ConversionRequest.java
│   │   │   ├── ConversionResponse.java
│   │   │   ├── RedemptionValidationRequest.java
│   │   │   ├── RedemptionValidationResponse.java
│   │   │   ├── RedemptionRequest.java
│   │   │   ├── RedemptionResponse.java
│   │   │   ├── RefundRequest.java
│   │   │   ├── RefundResponse.java
│   │   │   ├── ExpirationResponse.java
│   │   │   └── ExpirationJobResponse.java
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   ├── UserNotFoundException.java
│   │   │   ├── InvalidRedemptionException.java
│   │   │   ├── InsufficientPointsException.java
│   │   │   ├── OrderNotFoundException.java
│   │   │   └── RefundAlreadyProcessedException.java
│   │   ├── config/
│   │   │   ├── OpenApiConfig.java
│   │   │   └── SecurityConfig.java
│   │   └── util/
│   │       └── PointsCalculator.java
│   └── resources/
│       ├── application.properties
│       └── data.sql
└── test/
    └── java/com/ecommerce/loyalty/
        └── LoyaltyServiceTest.java
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- Git

### Installation

1. **Clone the repository**
   ```bash
   cd /app/temp/p95d48f27-d4da-4369-9cd0-e31968eea311/aa90f3d6-e99b-489d-84f2-a6eb430c8812/baf223d4-1b20-4ddd-8652-7365d006a606
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - **API Base URL:** http://localhost:8080/v1
   - **Swagger UI:** http://localhost:8080/swagger-ui.html
   - **H2 Console:** http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:mem:loyaltydb`
     - Username: `sa`
     - Password: _(leave empty)_

---

## 📡 API Endpoints

### 1. **Check Eligibility**
```http
GET /v1/users/{userId}/loyalty/eligibility
```
**Response:**
```json
{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "isEligible": true,
  "currentBalance": 3500,
  "minimumRequired": 500,
  "reason": "User meets minimum point requirement"
}
```

### 2. **Get Point Balance**
```http
GET /v1/users/{userId}/loyalty/balance
```

### 3. **Convert Points to Currency**
```http
POST /v1/loyalty/convert
Content-Type: application/json

{
  "points": 2500
}
```

### 4. **Validate Redemption**
```http
POST /v1/checkout/validate-redemption
Content-Type: application/json

{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "pointsToRedeem": 2000,
  "cartSubtotal": 50.00,
  "shippingCost": 5.00,
  "taxAmount": 3.85
}
```

### 5. **Redeem Points**
```http
POST /v1/checkout/redeem-points
Content-Type: application/json

{
  "userId": "550e8400-e29b-41d4-a716-446655440000",
  "orderId": "ORD-2026-001",
  "pointsToRedeem": 2000,
  "cartSubtotal": 50.00,
  "shippingCost": 5.00,
  "taxAmount": 3.85,
  "secondaryPayment": {
    "method": "CREDIT_CARD",
    "amount": 38.85,
    "paymentToken": "tok_visa_4242"
  }
}
```

### 6. **Refund Points**
```http
POST /v1/orders/{orderId}/refund-points
Content-Type: application/json

{
  "reason": "ORDER_CANCELED",
  "canceledBy": "CUSTOMER",
  "cancellationTimestamp": "2026-02-09T15:00:00Z"
}
```

### 7. **Get Expiration Details**
```http
GET /v1/users/{userId}/loyalty/expiration
```

### 8. **Expire Points (Admin)**
```http
POST /v1/admin/loyalty/expire-points?dryRun=false
```

---

## 🧪 Testing

### Run Unit Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify
```

### Test Coverage

The test suite covers:
- ✅ TC-LR-001: Eligibility validation
- ✅ TC-LR-002: Insufficient points scenario
- ✅ TC-LR-004: Point conversion
- ✅ TC-LR-005: Maximum redemption limit
- ✅ TC-LR-006: Insufficient balance
- ✅ TC-LR-007: Minimum cart subtotal
- ✅ TC-LR-008: Valid redemption
- ✅ TC-LR-009: Successful redemption
- ✅ TC-LR-010: Point refund
- ✅ TC-LR-011: Duplicate refund prevention

---

## 📊 Database Schema

### Tables

1. **users** - Registered users
2. **point_batches** - Point batches with 12-month expiration
3. **point_transactions** - All redemption/refund/expiration transactions
4. **orders** - Order records with point redemption details

### Sample Data

The application includes 5 sample users with varying point balances:
- **John Doe** - 3,500 points (eligible)
- **Jane Smith** - 7,500 points (eligible, can redeem max 5,000)
- **Bob Wilson** - 450 points (NOT eligible)
- **Alice Brown** - 1,200 points (some expiring soon)
- **Charlie Davis** - 500 points (minimum eligibility)

---

## 🔒 Security

- **Authentication:** JWT Bearer tokens (configured, currently permissive for development)
- **Authorization:** Role-based access control (Admin endpoints protected)
- **Input Validation:** Jakarta Validation annotations
- **SQL Injection Protection:** JPA/Hibernate parameterized queries
- **CSRF Protection:** Disabled for stateless API (enable for production)

---

## 📈 Business Rules

| Rule | Implementation |
|------|----------------|
| **F-01:** 500 point minimum | Eligibility endpoint validates minimum balance |
| **F-02:** 100 points = $1.00 | PointsCalculator with fixed conversion rate |
| **F-03:** 5,000 point max | Validation endpoint enforces maximum |
| **F-04:** Balance validation | Real-time balance checks before redemption |
| **F-05:** $20 cart minimum | Validation endpoint checks subtotal |
| **F-06:** Partial payment | RedemptionRequest supports secondary payment |
| **F-07:** 24-hour refund | RefundResponse tracks refund timestamp |
| **BR-01:** No shipping/tax payment | Points apply to subtotal only |
| **BR-02:** 12-month expiration | PointBatch tracks expiration dates |
| **BR-03:** No earning on redemption | Documented in business logic |

---

## 🛠️ Configuration

### Application Properties

Key configurations in `application.properties`:

```properties
# Loyalty Point Settings
app.loyalty.conversion-rate=100
app.loyalty.minimum-redemption=500
app.loyalty.maximum-redemption=5000
app.loyalty.minimum-cart-subtotal=20.00
app.loyalty.expiration-months=12
```

### Environment-Specific Profiles

Create `application-{profile}.properties` for different environments:
- `application-dev.properties`
- `application-staging.properties`
- `application-prod.properties`

---

## 📝 API Documentation

### OpenAPI Specification

The complete OpenAPI 3.0.3 specification is available at:
- **JSON:** http://localhost:8080/v3/api-docs
- **YAML:** http://localhost:8080/v3/api-docs.yaml
- **Interactive UI:** http://localhost:8080/swagger-ui.html

---

## 🐛 Error Handling

The API uses standard HTTP status codes and structured error responses:

```json
{
  "error": {
    "code": "INSUFFICIENT_BALANCE",
    "message": "Insufficient points. You have 2,500 points but attempted to redeem 3,000.",
    "timestamp": "2026-02-09T14:45:00Z",
    "details": {}
  }
}
```

### Error Codes

- `USER_NOT_FOUND` - 404
- `INSUFFICIENT_BALANCE` - 400
- `EXCEEDS_MAXIMUM` - 400
- `CART_BELOW_MINIMUM` - 400
- `ORDER_NOT_FOUND` - 404
- `REFUND_ALREADY_PROCESSED` - 409
- `INTERNAL_SERVER_ERROR` - 500

---

## 📦 Deployment

### Build JAR
```bash
mvn clean package
```

### Run JAR
```bash
java -jar target/loyalty-points-service-1.0.0.jar
```

### Docker (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/loyalty-points-service-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

---

## 🤝 Contributing

1. Follow the existing code structure
2. Write unit tests for new features
3. Update API documentation
4. Ensure all tests pass before committing

---

## 📄 License

Proprietary - E-Commerce Platform Team

---

## 📞 Support

**Contact:** ecommerce-api@example.com  
**Documentation:** See `API_SPECIFICATION_REPORT.md` and `Test_Cases_Loyalty_Rewards_Module.md`

---

**Status:** ✅ Production-Ready  
**Generated:** 2026-02-09  
**Feature ID:** REQ-LR-2026