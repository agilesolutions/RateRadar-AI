package com.agilesolutions.rateradar.economicmcpserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Exposes economic indicators and central-bank information through MCP.
 */
@SpringBootApplication
public class EconomicMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EconomicMcpServerApplication.class, args);
    }
}
