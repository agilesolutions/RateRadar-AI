package com.agilesolutions.rateradar.centralbank;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import com.agilesolutions.rateradar.centralbank.tools.CentralBankTools;
@SpringBootApplication
public class CentralBankApplication {
    public static void main(String[] args) { SpringApplication.run(CentralBankApplication.class, args); }
    @Bean ToolCallbackProvider centralBankCallbacks(CentralBankTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
