-- Sample Data for Loyalty Points System
-- Feature ID: REQ-LR-2026

-- Insert sample users
INSERT INTO users (user_id, email, first_name, last_name, password, active, created_at, updated_at)
VALUES 
    ('550e8400-e29b-41d4-a716-446655440000', 'john.doe@example.com', 'John', 'Doe', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('660e8400-e29b-41d4-a716-446655440001', 'jane.smith@example.com', 'Jane', 'Smith', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('770e8400-e29b-41d4-a716-446655440002', 'bob.wilson@example.com', 'Bob', 'Wilson', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('880e8400-e29b-41d4-a716-446655440003', 'alice.brown@example.com', 'Alice', 'Brown', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('990e8400-e29b-41d4-a716-446655440004', 'charlie.davis@example.com', 'Charlie', 'Davis', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert point batches for users
-- User 1: John Doe - 3,500 points (eligible, above minimum)
INSERT INTO point_batches (batch_id, user_id, points_earned, points_remaining, earned_date, expiration_date, status, created_at)
VALUES 
    ('a1111111-1111-1111-1111-111111111111', '550e8400-e29b-41d4-a716-446655440000', 1500, 1500, DATEADD('MONTH', -6, CURRENT_TIMESTAMP), DATEADD('MONTH', 6, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP),
    ('a2222222-2222-2222-2222-222222222222', '550e8400-e29b-41d4-a716-446655440000', 2000, 2000, DATEADD('MONTH', -3, CURRENT_TIMESTAMP), DATEADD('MONTH', 9, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP);

-- User 2: Jane Smith - 7,500 points (eligible, can redeem max 5000)
INSERT INTO point_batches (batch_id, user_id, points_earned, points_remaining, earned_date, expiration_date, status, created_at)
VALUES 
    ('b1111111-1111-1111-1111-111111111111', '660e8400-e29b-41d4-a716-446655440001', 3000, 3000, DATEADD('MONTH', -8, CURRENT_TIMESTAMP), DATEADD('MONTH', 4, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP),
    ('b2222222-2222-2222-2222-222222222222', '660e8400-e29b-41d4-a716-446655440001', 2500, 2500, DATEADD('MONTH', -5, CURRENT_TIMESTAMP), DATEADD('MONTH', 7, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP),
    ('b3333333-3333-3333-3333-333333333333', '660e8400-e29b-41d4-a716-446655440001', 2000, 2000, DATEADD('MONTH', -2, CURRENT_TIMESTAMP), DATEADD('MONTH', 10, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP);

-- User 3: Bob Wilson - 450 points (NOT eligible, below minimum)
INSERT INTO point_batches (batch_id, user_id, points_earned, points_remaining, earned_date, expiration_date, status, created_at)
VALUES 
    ('c1111111-1111-1111-1111-111111111111', '770e8400-e29b-41d4-a716-446655440002', 450, 450, DATEADD('MONTH', -4, CURRENT_TIMESTAMP), DATEADD('MONTH', 8, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP);

-- User 4: Alice Brown - 1,200 points with some expiring soon
INSERT INTO point_batches (batch_id, user_id, points_earned, points_remaining, earned_date, expiration_date, status, created_at)
VALUES 
    ('d1111111-1111-1111-1111-111111111111', '880e8400-e29b-41d4-a716-446655440003', 500, 500, DATEADD('DAY', -350, CURRENT_TIMESTAMP), DATEADD('DAY', 15, CURRENT_TIMESTAMP), 'EXPIRING_SOON', CURRENT_TIMESTAMP),
    ('d2222222-2222-2222-2222-222222222222', '880e8400-e29b-41d4-a716-446655440003', 700, 700, DATEADD('MONTH', -2, CURRENT_TIMESTAMP), DATEADD('MONTH', 10, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP);

-- User 5: Charlie Davis - Exactly 500 points (minimum eligibility)
INSERT INTO point_batches (batch_id, user_id, points_earned, points_remaining, earned_date, expiration_date, status, created_at)
VALUES 
    ('e1111111-1111-1111-1111-111111111111', '990e8400-e29b-41d4-a716-446655440004', 500, 500, DATEADD('MONTH', -1, CURRENT_TIMESTAMP), DATEADD('MONTH', 11, CURRENT_TIMESTAMP), 'ACTIVE', CURRENT_TIMESTAMP);

-- Insert sample orders (for refund testing)
INSERT INTO orders (order_id, user_id, cart_subtotal, shipping_cost, tax_amount, points_discount, points_redeemed, final_total, status, secondary_payment_method, secondary_payment_amount, created_at, updated_at)
VALUES 
    ('ORD-2026-001234', '550e8400-e29b-41d4-a716-446655440000', 50.00, 5.00, 3.85, 20.00, 2000, 38.85, 'CONFIRMED', 'CREDIT_CARD', 38.85, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
    ('ORD-2026-001235', '660e8400-e29b-41d4-a716-446655440001', 100.00, 10.00, 7.70, 50.00, 5000, 67.70, 'PROCESSING', 'PAYPAL', 67.70, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert sample transactions
INSERT INTO point_transactions (transaction_id, user_id, order_id, type, points, discount_amount, status, notes, timestamp)
VALUES 
    ('t1111111-1111-1111-1111-111111111111', '550e8400-e29b-41d4-a716-446655440000', 'ORD-2026-001234', 'REDEMPTION', 2000, 20.00, 'COMPLETED', 'Points redeemed during checkout', CURRENT_TIMESTAMP),
    ('t2222222-2222-2222-2222-222222222222', '660e8400-e29b-41d4-a716-446655440001', 'ORD-2026-001235', 'REDEMPTION', 5000, 50.00, 'COMPLETED', 'Points redeemed during checkout', CURRENT_TIMESTAMP);

-- Note: Password is 'password123' hashed with BCrypt