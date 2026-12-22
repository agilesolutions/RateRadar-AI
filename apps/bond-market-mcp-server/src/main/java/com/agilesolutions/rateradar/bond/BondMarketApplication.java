package com.agilesolutions.rateradar.bond;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import com.agilesolutions.rateradar.bond.tools.BondTools;
@SpringBootApplication
public class BondMarketApplication {
    public static void main(String[] args) { SpringApplication.run(BondMarketApplication.class, args); }
    @Bean ToolCallbackProvider bondCallbacks(BondTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
