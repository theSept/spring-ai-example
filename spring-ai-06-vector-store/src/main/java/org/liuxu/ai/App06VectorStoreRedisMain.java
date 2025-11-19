package org.liuxu.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 使用redis-stack 作为向量数据库存储向量浮点数组
 *
 * @date: 2025-10-26
 * @author: liuxu
 */
@SpringBootApplication
public class App06VectorStoreRedisMain {
    public static void main(String[] args) {
        /**
         * 启动redis
         * docker run -d --name redis-stack -p 6379:6379 -p 8001:8001 -e REDIS_ARGS="--requirepass 123456" redis/redis-stack:latest
         */
        SpringApplication.run(App06VectorStoreRedisMain.class, args);
    }
}
