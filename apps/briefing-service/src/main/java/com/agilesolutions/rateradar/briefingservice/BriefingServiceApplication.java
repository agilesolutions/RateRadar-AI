package com.agilesolutions.rateradar.briefingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Creates investor briefings and dispatches notification events.
 */
@SpringBootApplication
public class BriefingServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(BriefingServiceApplication.class, args);
    }
}
