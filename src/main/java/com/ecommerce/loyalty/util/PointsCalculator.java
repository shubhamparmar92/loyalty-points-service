package com.ecommerce.loyalty.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility class for points-to-currency conversion
 * Conversion Rate: 100 points = $1.00 USD
 * Maps to: F-02
 */
@Component
public class PointsCalculator {

    public static final int CONVERSION_RATE = 100;
    private static final BigDecimal CONVERSION_DIVISOR = new BigDecimal(CONVERSION_RATE);

    /**
     * Converts points to USD currency
     * @param points Number of points to convert
     * @return Discount amount in USD
     */
    public BigDecimal convertPointsToCurrency(int points) {
        return BigDecimal.valueOf(points)
                .divide(CONVERSION_DIVISOR, 2, RoundingMode.HALF_UP);
    }

    /**
     * Converts USD currency to points
     * @param amount Amount in USD
     * @return Number of points
     */
    public int convertCurrencyToPoints(BigDecimal amount) {
        return amount.multiply(CONVERSION_DIVISOR)
                .setScale(0, RoundingMode.DOWN)
                .intValue();
    }
}