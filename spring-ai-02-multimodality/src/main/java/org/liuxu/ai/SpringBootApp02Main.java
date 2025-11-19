package org.liuxu.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 多模态
 *
 * @date: 2025-10-16
 * @author: liuxu
 */
@SpringBootApplication
public class SpringBootApp02Main {
    public static void main(String[] args) {

        SpringApplication springApplication = new SpringApplication(SpringBootApp02Main.class);
        // 报错：Web application could not be started as there was no org.springframework.boot.web.reactive.server.ReactiveWebServerFactory bean defined in the context.
        springApplication.setWebApplicationType(WebApplicationType.NONE); // 手动指定不是web项目，避免报错
        ConfigurableApplicationContext applicationContext = springApplication.run(args);

    }
}
