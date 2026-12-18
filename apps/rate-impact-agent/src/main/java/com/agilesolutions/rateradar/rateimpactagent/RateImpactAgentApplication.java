package com.agilesolutions.rateradar.rateimpactagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Assesses potential implications of macroeconomic signals for financial product rates.
 */
@SpringBootApplication
public class RateImpactAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(RateImpactAgentApplication.class, args);
    }
}
