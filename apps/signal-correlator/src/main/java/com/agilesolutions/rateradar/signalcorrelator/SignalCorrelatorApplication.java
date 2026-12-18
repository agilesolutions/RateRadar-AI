package com.agilesolutions.rateradar.signalcorrelator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Consumes economic observations and detects correlated market signals.
 */
@SpringBootApplication
public class SignalCorrelatorApplication {

    public static void main(String[] args) {
        SpringApplication.run(SignalCorrelatorApplication.class, args);
    }
}
