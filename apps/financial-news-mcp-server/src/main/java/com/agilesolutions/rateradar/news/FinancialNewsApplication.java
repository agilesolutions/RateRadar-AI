package com.agilesolutions.rateradar.news;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import com.agilesolutions.rateradar.news.tools.NewsTools;
@SpringBootApplication
public class FinancialNewsApplication {
    public static void main(String[] args) { SpringApplication.run(FinancialNewsApplication.class,args); }
    @Bean ToolCallbackProvider newsCallbacks(NewsTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
