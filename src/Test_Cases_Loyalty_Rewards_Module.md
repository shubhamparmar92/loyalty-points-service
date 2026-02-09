# Test Cases Document: Loyalty Rewards Module

**Project:** E-Commerce Checkout Enhancements  
**Feature ID:** REQ-LR-2026  
**Document Version:** 1.0  
**Date:** 2026  
**Prepared By:** Test Case Generator Agent

---

## Table of Contents
1. [Introduction](#introduction)
2. [Test Case Summary](#test-case-summary)
3. [Functional Test Cases](#functional-test-cases)
4. [Negative Test Cases](#negative-test-cases)
5. [Edge Case Test Scenarios](#edge-case-test-scenarios)
6. [Traceability Matrix](#traceability-matrix)

---

## 1. Introduction

This document contains comprehensive test cases for the **Smart Loyalty Point Redemption** feature as described in the Business Requirement Document (BRD) REQ-LR-2026. The test cases ensure complete coverage of all functional requirements, business rules, and edge cases.

---

## 2. Test Case Summary

| **Category**               | **Count** |
|----------------------------|-----------|
| Functional Test Cases      | 15        |
| Negative Test Cases        | 10        |
| Edge Case Test Scenarios   | 8         |
| **Total**                  | **33**    |

---

## 3. Functional Test Cases

### **TC-LR-001: Verify Redeem Points Option Visibility for Eligible Users**

**Requirement ID:** F-01  
**Priority:** High  
**Test Type:** Functional - Positive

**Pre-conditions:**
- User is registered and logged in
- User has a loyalty point balance ≥ 500 points

**Test Steps:**
1. Log in to the application with valid credentials
2. Add items to the cart
3. Navigate to the checkout page
4. Observe the payment options section

**Expected Result:**
- The "Redeem Points" option is visible and enabled

**Post-conditions:**
- User can proceed to redeem points

---

### **TC-LR-002: Verify Redeem Points Option is Hidden for Users with Less Than 500 Points**

**Requirement ID:** F-01  
**Priority:** High  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is registered and logged in
- User has a loyalty point balance < 500 points (e.g., 450 points)

**Test Steps:**
1. Log in to the application
2. Add items to the cart
3. Navigate to the checkout page
4. Observe the payment options section

**Expected Result:**
- The "Redeem Points" option is NOT visible or is disabled

**Post-conditions:**
- User cannot redeem points

---

### **TC-LR-003: Verify Redeem Points Option is Hidden for Guest Users**

**Requirement ID:** F-01  
**Priority:** High  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is NOT logged in (guest checkout)

**Test Steps:**
1. Browse the application without logging in
2. Add items to the cart
3. Navigate to the checkout page
4. Observe the payment options section

**Expected Result:**
- The "Redeem Points" option is NOT visible

**Post-conditions:**
- Guest user cannot redeem points

---

### **TC-LR-004: Verify Points to Dollar Conversion Rate (100 points = $1.00)**

**Requirement ID:** F-02  
**Priority:** High  
**Test Type:** Functional - Positive

**Pre-conditions:**
- User is logged in
- User has at least 1,000 loyalty points
- Cart subtotal is ≥ $20.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 1,000 points to redeem
4. Observe the discount applied

**Expected Result:**
- Discount of $10.00 is applied to the order
- Remaining balance reflects the deduction

**Post-conditions:**
- User's point balance is reduced by 1,000 points

---

### **TC-LR-005: Verify Maximum Redemption Limit (5,000 Points / $50.00)**

**Requirement ID:** F-03  
**Priority:** High  
**Test Type:** Functional - Boundary

**Pre-conditions:**
- User is logged in
- User has at least 5,000 loyalty points
- Cart subtotal is ≥ $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 5,000 points to redeem
4. Observe the discount applied

**Expected Result:**
- Discount of $50.00 is applied
- System accepts the redemption

**Post-conditions:**
- User's point balance is reduced by 5,000 points

---

### **TC-LR-006: Verify System Rejects Redemption Above Maximum Limit (>5,000 Points)**

**Requirement ID:** F-03  
**Priority:** High  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is logged in
- User has at least 6,000 loyalty points
- Cart subtotal is ≥ $60.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Attempt to enter 6,000 points to redeem
4. Submit the redemption request

**Expected Result:**
- System displays an error message: "Maximum redemption limit is 5,000 points ($50.00) per transaction"
- Redemption is not processed

**Post-conditions:**
- User's point balance remains unchanged

---

### **TC-LR-007: Verify System Prevents Redemption Exceeding Available Balance**

**Requirement ID:** F-04  
**Priority:** High  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is logged in
- User has exactly 2,000 loyalty points
- Cart subtotal is ≥ $30.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Attempt to enter 2,500 points to redeem
4. Submit the redemption request

**Expected Result:**
- System displays an error message: "Insufficient points. You have 2,000 points available"
- Redemption is not processed

**Post-conditions:**
- User's point balance remains 2,000 points

---

### **TC-LR-008: Verify Points Cannot Be Redeemed if Cart Subtotal < $20.00**

**Requirement ID:** F-05  
**Priority:** High  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is logged in
- User has at least 1,000 loyalty points
- Cart subtotal is $15.00 (below minimum)

**Test Steps:**
1. Navigate to checkout
2. Observe the "Redeem Points" option

**Expected Result:**
- The "Redeem Points" option is disabled or shows a message: "Minimum cart value of $20.00 required to redeem points"

**Post-conditions:**
- User cannot redeem points

---

### **TC-LR-009: Verify Points Can Be Redeemed When Cart Subtotal = $20.00 (Boundary)**

**Requirement ID:** F-05  
**Priority:** Medium  
**Test Type:** Functional - Boundary

**Pre-conditions:**
- User is logged in
- User has at least 1,000 loyalty points
- Cart subtotal is exactly $20.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter 500 points to redeem
4. Submit the redemption

**Expected Result:**
- System accepts the redemption
- Discount of $5.00 is applied

**Post-conditions:**
- User's point balance is reduced by 500 points

---

### **TC-LR-010: Verify Partial Payment with Secondary Payment Method**

**Requirement ID:** F-06  
**Priority:** High  
**Test Type:** Functional - Positive

**Pre-conditions:**
- User is logged in
- User has 3,000 loyalty points
- Cart total is $50.00

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Redeem 3,000 points ($30.00 discount)
4. Observe the remaining balance
5. Select a secondary payment method (Credit Card or PayPal)
6. Complete the transaction

**Expected Result:**
- System applies $30.00 discount from points
- Remaining balance of $20.00 is displayed
- UI prompts for secondary payment method
- Transaction completes successfully

**Post-conditions:**
- User's point balance is reduced by 3,000 points
- Order is placed successfully

---

### **TC-LR-011: Verify Points Refund on Order Cancellation Within 24 Hours**

**Requirement ID:** F-07  
**Priority:** High  
**Test Type:** Functional - Positive

**Pre-conditions:**
- User placed an order using 2,000 loyalty points
- Order status is "Confirmed"

**Test Steps:**
1. Cancel the order
2. Wait for system processing (up to 24 hours)
3. Check the user's loyalty point balance

**Expected Result:**
- 2,000 points are refunded to the user's account within 24 hours
- User receives a notification about the refund

**Post-conditions:**
- User's point balance is restored

---

### **TC-LR-012: Verify Points Cannot Be Used for Shipping Fees**

**Requirement ID:** Business Rule  
**Priority:** Medium  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is logged in
- User has 5,000 loyalty points
- Cart subtotal is $40.00
- Shipping fee is $10.00

**Test Steps:**
1. Navigate to checkout
2. Redeem 4,000 points ($40.00)
3. Observe the final order breakdown

**Expected Result:**
- Points discount applies only to cart subtotal
- Shipping fee of $10.00 remains unchanged
- Total payable = $10.00 (shipping only)

**Post-conditions:**
- User must pay shipping separately

---

### **TC-LR-013: Verify Points Cannot Be Used for Taxes**

**Requirement ID:** Business Rule  
**Priority:** Medium  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is logged in
- User has 3,000 loyalty points
- Cart subtotal is $30.00
- Tax amount is $3.00

**Test Steps:**
1. Navigate to checkout
2. Redeem 3,000 points ($30.00)
3. Observe the final order breakdown

**Expected Result:**
- Points discount applies only to cart subtotal
- Tax amount of $3.00 remains unchanged
- Total payable = $3.00 (tax only)

**Post-conditions:**
- User must pay tax separately

---

### **TC-LR-014: Verify Points Expiry After 12 Months**

**Requirement ID:** Business Rule  
**Priority:** Medium  
**Test Type:** Functional - Positive

**Pre-conditions:**
- User has 1,000 points earned on January 1, 2025
- Current date is January 2, 2026 (12 months + 1 day later)

**Test Steps:**
1. Log in to the application
2. Navigate to the loyalty points balance page
3. Observe the point balance

**Expected Result:**
- The 1,000 points earned on January 1, 2025, are expired and removed from the balance
- User receives a notification about expired points

**Post-conditions:**
- Expired points are no longer available for redemption

---

### **TC-LR-015: Verify Users Cannot Earn Points on Transactions Where Points Were Redeemed**

**Requirement ID:** Business Rule  
**Priority:** Medium  
**Test Type:** Functional - Negative

**Pre-conditions:**
- User is logged in
- User has 2,000 loyalty points
- Cart subtotal is $50.00
- Normal earning rate is 10 points per $1 spent

**Test Steps:**
1. Navigate to checkout
2. Redeem 2,000 points ($20.00 discount)
3. Complete the purchase
4. Check the loyalty points balance after order completion

**Expected Result:**
- No new points are earned from this transaction
- User's point balance reflects only the deduction (2,000 points redeemed)

**Post-conditions:**
- Point balance is reduced by 2,000 points with no new points added

---

## 4. Negative Test Cases

### **TC-LR-NEG-001: Attempt to Redeem Points with Invalid Characters**

**Requirement ID:** F-02, F-04  
**Priority:** Medium  
**Test Type:** Negative - Input Validation

**Pre-conditions:**
- User is logged in
- User has 3,000 loyalty points

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter invalid input (e.g., "abc", "@#$", "1.5", "-500")
4. Attempt to submit

**Expected Result:**
- System displays an error: "Please enter a valid whole number of points"
- Redemption is not processed

**Post-conditions:**
- User's point balance remains unchanged

---

### **TC-LR-NEG-002: Attempt to Redeem Zero Points**

**Requirement ID:** F-04  
**Priority:** Low  
**Test Type:** Negative - Boundary

**Pre-conditions:**
- User is logged in
- User has 1,000 loyalty points

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter "0" points
4. Attempt to submit

**Expected Result:**
- System displays an error: "Please enter a valid number of points to redeem"
- No discount is applied

**Post-conditions:**
- User's point balance remains unchanged

---

### **TC-LR-NEG-003: Attempt to Redeem Negative Points**

**Requirement ID:** F-04  
**Priority:** Low  
**Test Type:** Negative - Input Validation

**Pre-conditions:**
- User is logged in
- User has 2,000 loyalty points

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter "-1000" points
4. Attempt to submit

**Expected Result:**
- System displays an error: "Please enter a positive number of points"
- Redemption is not processed

**Post-conditions:**
- User's point balance remains unchanged

---

### **TC-LR-NEG-004: Session Timeout During Points Redemption**

**Requirement ID:** F-01, F-06  
**Priority:** Medium  
**Test Type:** Negative - Session Management

**Pre-conditions:**
- User is logged in
- User has 2,000 loyalty points
- User session timeout is set to 15 minutes

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Wait for session to expire (>15 minutes)
4. Attempt to complete the redemption

**Expected Result:**
- System redirects to login page
- Error message: "Session expired. Please log in again"
- Points are not deducted

**Post-conditions:**
- User must log in again to proceed
- Point balance remains unchanged

---

### **TC-LR-NEG-005: Attempt Redemption with Expired Points Only**

**Requirement ID:** Business Rule (12-month expiry)  
**Priority:** Medium  
**Test Type:** Negative - Business Rule

**Pre-conditions:**
- User has 1,500 points, all of which expired yesterday
- User's current available balance is 0 points

**Test Steps:**
1. Navigate to checkout
2. Observe the "Redeem Points" option

**Expected Result:**
- "Redeem Points" option is disabled or not visible
- Message displayed: "You do not have sufficient active points to redeem"

**Post-conditions:**
- User cannot redeem points

---

### **TC-LR-NEG-006: Attempt to Apply Points Twice in Same Transaction**

**Requirement ID:** F-04  
**Priority:** Medium  
**Test Type:** Negative - Duplicate Action

**Pre-conditions:**
- User is logged in
- User has 3,000 loyalty points
- Cart subtotal is $50.00

**Test Steps:**
1. Navigate to checkout
2. Redeem 1,000 points ($10.00 discount)
3. Attempt to redeem another 1,000 points in the same transaction

**Expected Result:**
- System either:
  - Replaces the first redemption with the second, OR
  - Displays an error: "Points already applied. Please modify your existing redemption"
- Total points redeemed does not exceed user's available balance

**Post-conditions:**
- Only one valid redemption is applied

---

### **TC-LR-NEG-007: Concurrent Redemption Attempts (Race Condition)**

**Requirement ID:** F-04  
**Priority:** High  
**Test Type:** Negative - Concurrency

**Pre-conditions:**
- User is logged in on two different devices/browsers
- User has exactly 2,000 loyalty points

**Test Steps:**
1. On Device A: Navigate to checkout and redeem 2,000 points
2. On Device B: Simultaneously navigate to checkout and attempt to redeem 2,000 points
3. Submit both redemptions at the same time

**Expected Result:**
- Only one redemption succeeds
- The second attempt displays an error: "Insufficient points available"
- User's balance is deducted only once (2,000 points)

**Post-conditions:**
- Point balance = 0
- System maintains data integrity

---

### **TC-LR-NEG-008: Attempt to Modify Order After Points Redemption**

**Requirement ID:** F-04, F-07  
**Priority:** Medium  
**Test Type:** Negative - Order Modification

**Pre-conditions:**
- User placed an order using 3,000 points
- Order status is "Processing"

**Test Steps:**
1. Attempt to modify the order (e.g., change items, quantity)
2. Observe system behavior

**Expected Result:**
- System either:
  - Prevents order modification, OR
  - Cancels the original order and refunds points, then allows a new order
- Clear messaging is provided to the user

**Post-conditions:**
- Points are handled correctly based on system policy

---

### **TC-LR-NEG-009: Attempt Redemption During System Maintenance**

**Requirement ID:** F-01  
**Priority:** Low  
**Test Type:** Negative - System Availability

**Pre-conditions:**
- Loyalty points system is under maintenance
- User is logged in with 2,000 points

**Test Steps:**
1. Navigate to checkout
2. Observe the "Redeem Points" option

**Expected Result:**
- "Redeem Points" option is disabled
- Message displayed: "Loyalty points redemption is temporarily unavailable. Please try again later"

**Post-conditions:**
- User can complete checkout using other payment methods

---

### **TC-LR-NEG-010: SQL Injection Attempt in Points Input Field**

**Requirement ID:** Security - Input Validation  
**Priority:** High  
**Test Type:** Negative - Security

**Pre-conditions:**
- User is logged in
- User has 2,000 loyalty points

**Test Steps:**
1. Navigate to checkout
2. Select "Redeem Points"
3. Enter SQL injection string (e.g., "1000'; DROP TABLE users;--")
4. Attempt to submit

**Expected Result:**
- System sanitizes input and displays an error: "Invalid input"
- No SQL injection occurs
- Database remains intact

**Post-conditions:**
- System security is maintained
- User's point balance remains unchanged

---

## 5. Edge Case Test Scenarios

### **TC-LR-EDGE-001: Redeem Exactly Available Balance**

**Requirement ID:** F-04  
**Priority:** Medium  
**Test Type:** Edge Case - Boundary

**Pre-conditions:**
- User is logged in
- User has exactly 2,500 loyalty points
- Cart subtotal is $30.00

**Test Steps:**
1. Navigate to checkout
2. Redeem exactly 2,500 points
3. Complete the transaction

**Expected Result:**
- Discount of $25.00 is applied
- User's point balance becomes 0
- Transaction completes successfully

**Post-conditions:**
- Point balance = 0

---

### **TC-LR-EDGE-002: Cart Subtotal Exactly Equals Maximum Redemption Value**

**Requirement ID:** F-03, F-05  
**Priority:** Medium  
**Test Type:** Edge Case - Boundary

**Pre-conditions:**
- User is logged in
- User has 5,000 loyalty points
- Cart subtotal is exactly $50.00

**Test Steps:**
1. Navigate to checkout
2. Redeem 5,000 points ($50.00)
3. Observe the final amount

**Expected Result:**
- Full cart subtotal is covered by points
- User still needs to pay for shipping and taxes (if applicable)
- Transaction proceeds successfully

**Post-conditions:**
- Point balance is reduced by 5,000 points

---

### **TC-LR-EDGE-003: Points Earned on Exact Expiry Date (12 Months)**

**Requirement ID:** Business Rule (12-month expiry)  
**Priority:** Medium  
**Test Type:** Edge Case - Boundary

**Pre-conditions:**
- User has 1,000 points earned on January 1, 2025
- Current date is January 1, 2026 (exactly 12 months later)

**Test Steps:**
1. Log in to the application
2. Navigate to checkout
3. Attempt to redeem points

**Expected Result:**
- Points are still available (expiry occurs AFTER 12 months, not on the 12-month anniversary)
- OR system clearly defines if expiry is inclusive/exclusive of the 12-month date

**Post-conditions:**
- Behavior aligns with documented expiry policy

---

### **TC-LR-EDGE-004: Multiple Items in Cart with Varying Prices**

**Requirement ID:** F-02, F-05  
**Priority:** Medium  
**Test Type:** Edge Case - Complex Scenario

**Pre-conditions:**
- User is logged in
- User has 3,000 loyalty points
- Cart contains:
  - Item A: $5.00
  - Item B: $10.00
  - Item C: $8.00
  - Total subtotal: $23.00

**Test Steps:**
1. Navigate to checkout
2. Redeem 2,000 points ($20.00)
3. Observe the discount application

**Expected Result:**
- Discount of $20.00 is applied to the total subtotal
- Remaining amount to pay: $3.00 (plus taxes/shipping)
- Transaction completes successfully

**Post-conditions:**
- Point balance is reduced by 2,000 points

---

### **TC-LR-EDGE-005: User Has Exactly 500 Points (Minimum Eligibility)**

**Requirement ID:** F-01  
**Priority:** Medium  
**Test Type:** Edge Case - Boundary

**Pre-conditions:**
- User is logged in
- User has exactly 500 loyalty points

**Test Steps:**
1. Navigate to checkout
2. Observe the "Redeem Points" option

**Expected Result:**
- "Redeem Points" option is visible and enabled
- User can redeem up to 500 points ($5.00)

**Post-conditions:**
- User is eligible to redeem points

---

### **TC-LR-EDGE-006: Cart Subtotal is $19.99 (Just Below Minimum)**

**Requirement ID:** F-05  
**Priority:** Medium  
**Test Type:** Edge Case - Boundary

**Pre-conditions:**
- User is logged in
- User has 2,000 loyalty points
- Cart subtotal is $19.99

**Test Steps:**
1. Navigate to checkout
2. Observe the "Redeem Points" option

**Expected Result:**
- "Redeem Points" option is disabled
- Message displayed: "Minimum cart value of $20.00 required to redeem points"

**Post-conditions:**
- User cannot redeem points

---

### **TC-LR-EDGE-007: Refund Processed Exactly at 24-Hour Mark**

**Requirement ID:** F-07  
**Priority:** Medium  
**Test Type:** Edge Case - Boundary

**Pre-conditions:**
- User canceled an order that used 3,000 points
- Cancellation was processed 24 hours ago

**Test Steps:**
1. Check user's loyalty point balance at exactly the 24-hour mark

**Expected Result:**
- 3,000 points are refunded to the user's account
- Refund notification is sent

**Post-conditions:**
- Point balance is restored

---

### **TC-LR-EDGE-008: User Redeems Points in Multiple Currencies**

**Requirement ID:** F-02  
**Priority:** Low  
**Test Type:** Edge Case - Multi-Currency

**Pre-conditions:**
- User is logged in
- User has 2,000 loyalty points
- System supports multiple currencies (USD, EUR, GBP)
- User's account is set to EUR

**Test Steps:**
1. Navigate to checkout
2. Redeem 1,000 points
3. Observe the discount amount

**Expected Result:**
- System converts points to the user's selected currency
- Conversion rate is clearly documented (e.g., 100 points = €0.85 if EUR)
- Discount is applied correctly in EUR

**Post-conditions:**
- Point balance is reduced by 1,000 points

---

## 6. Traceability Matrix

| **Test Case ID**   | **Requirement ID** | **Test Type**        | **Priority** |
|--------------------|--------------------|----------------------|--------------|
| TC-LR-001          | F-01               | Functional - Positive| High         |
| TC-LR-002          | F-01               | Functional - Negative| High         |
| TC-LR-003          | F-01               | Functional - Negative| High         |
| TC-LR-004          | F-02               | Functional - Positive| High         |
| TC-LR-005          | F-03               | Functional - Boundary| High         |
| TC-LR-006          | F-03               | Functional - Negative| High         |
| TC-LR-007          | F-04               | Functional - Negative| High         |
| TC-LR-008          | F-05               | Functional - Negative| High         |
| TC-LR-009          | F-05               | Functional - Boundary| Medium       |
| TC-LR-010          | F-06               | Functional - Positive| High         |
| TC-LR-011          | F-07               | Functional - Positive| High         |
| TC-LR-012          | Business Rule      | Functional - Negative| Medium       |
| TC-LR-013          | Business Rule      | Functional - Negative| Medium       |
| TC-LR-014          | Business Rule      | Functional - Positive| Medium       |
| TC-LR-015          | Business Rule      | Functional - Negative| Medium       |
| TC-LR-NEG-001      | F-02, F-04         | Negative - Validation| Medium       |
| TC-LR-NEG-002      | F-04               | Negative - Boundary  | Low          |
| TC-LR-NEG-003      | F-04               | Negative - Validation| Low          |
| TC-LR-NEG-004      | F-01, F-06         | Negative - Session   | Medium       |
| TC-LR-NEG-005      | Business Rule      | Negative - Business  | Medium       |
| TC-LR-NEG-006      | F-04               | Negative - Duplicate | Medium       |
| TC-LR-NEG-007      | F-04               | Negative - Concurrency| High        |
| TC-LR-NEG-008      | F-04, F-07         | Negative - Modification| Medium     |
| TC-LR-NEG-009      | F-01               | Negative - Availability| Low        |
| TC-LR-NEG-010      | Security           | Negative - Security  | High         |
| TC-LR-EDGE-001     | F-04               | Edge Case - Boundary | Medium       |
| TC-LR-EDGE-002     | F-03, F-05         | Edge Case - Boundary | Medium       |
| TC-LR-EDGE-003     | Business Rule      | Edge Case - Boundary | Medium       |
| TC-LR-EDGE-004     | F-02, F-05         | Edge Case - Complex  | Medium       |
| TC-LR-EDGE-005     | F-01               | Edge Case - Boundary | Medium       |
| TC-LR-EDGE-006     | F-05               | Edge Case - Boundary | Medium       |
| TC-LR-EDGE-007     | F-07               | Edge Case - Boundary | Medium       |
| TC-LR-EDGE-008     | F-02               | Edge Case - Multi-Currency| Low    |

---

## Test Execution Notes

### **Smoke Test Suite** (Critical Path - Pre-Release)
- TC-LR-001
- TC-LR-004
- TC-LR-005
- TC-LR-010
- TC-LR-011

### **Sanity Test Suite** (Post-Deployment Verification)
- TC-LR-002
- TC-LR-003
- TC-LR-006
- TC-LR-007
- TC-LR-008

### **Regression Test Suite** (Full Coverage)
- All test cases (TC-LR-001 through TC-LR-EDGE-008)

---

## Ambiguous Requirements Flagged for Clarification

1. **Points Expiry Precision:** Does the 12-month expiry occur at the start of the 12th month, end of the 12th month, or exactly 365 days after earning? (See TC-LR-EDGE-003)

2. **Multi-Currency Support:** How are points converted in different currencies? Is the conversion rate fixed or dynamic? (See TC-LR-EDGE-008)

3. **Partial Refunds:** If a user cancels only part of an order (e.g., one item from a multi-item order), how are points refunded proportionally?

4. **Duplicate Redemption Behavior:** Should the system allow users to modify their points redemption before checkout, or is it a one-time action? (See TC-LR-NEG-006)

5. **Order Modification Policy:** Can users modify orders after points have been redeemed? What happens to the redeemed points in such cases? (See TC-LR-NEG-008)

---

## Document Approval

| **Role**              | **Name** | **Signature** | **Date** |
|-----------------------|----------|---------------|-----------|
| QA Lead               |          |               |           |
| Product Owner         |          |               |           |
| Development Lead      |          |               |           |

---

**End of Test Cases Document**