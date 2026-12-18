package com.agilesolutions.rateradar.macroscheduler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class MacroSchedulerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MacroSchedulerApplication.class, args);
    }
}
