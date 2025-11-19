package org.liuxu.ai;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

/**
 * @date: 2025-10-26
 * @author: liuxu
 */
@SpringBootApplication
public class App05MCPServerMain {
    public static void main(String[] args) {
        org.springframework.boot.SpringApplication.run(App05MCPServerMain.class, args);
    }

    // 服务端使用Spring Boot和Spring AI的工具注解实现工具的自动注册：
    @Bean
    public ToolCallbackProvider toolCallbackProvider(WeatherService weatherService) {
        return MethodToolCallbackProvider.builder().toolObjects(weatherService).build();
    }

}
