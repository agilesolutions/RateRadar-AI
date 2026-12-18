package com.agilesolutions.rateradar.investigationagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Orchestrates goal-oriented investigations using Embabel.
 */
@SpringBootApplication
public class InvestigationAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(InvestigationAgentApplication.class, args);
    }
}
