package org.liuxu.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 聊天记忆功能，将聊天记录存储在关系型数据库中
 *
 * @date: 2025-10-21
 * @author: liuxu
 */
@SpringBootApplication
public class App03ChatMemory {
    public static void main(String[] args) {
        SpringApplication springApplication = new SpringApplication(App03ChatMemory.class);
        // 错误：Web application could not be started as there was no org.springframework.boot.web.reactive.server.ReactiveWebServerFactory bean defined in the context.
        // 设置不是web项目
        springApplication.setWebApplicationType(WebApplicationType.NONE);
        springApplication.run(args);
    }
}
