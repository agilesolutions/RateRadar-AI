package com.agilesolutions.rateradar.fx;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import com.agilesolutions.rateradar.fx.tools.FxTools;
@SpringBootApplication
public class FxMarketApplication {
    public static void main(String[] args) { SpringApplication.run(FxMarketApplication.class,args); }
    @Bean ToolCallbackProvider fxCallbacks(FxTools tools) {
        return MethodToolCallbackProvider.builder().toolObjects(tools).build();
    }
}
