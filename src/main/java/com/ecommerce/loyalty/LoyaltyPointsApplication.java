package com.ecommerce.loyalty;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Main Application Class for Smart Loyalty Point Redemption Service
 * Feature ID: REQ-LR-2026
 * 
 * @author E-Commerce Platform Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableScheduling
@EnableTransactionManagement
public class LoyaltyPointsApplication {

    public static void main(String[] args) {
        SpringApplication.run(LoyaltyPointsApplication.class, args);
    }
}