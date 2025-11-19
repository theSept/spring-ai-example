package org.liuxu.ai;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * 向量存储
 *
 * @date: 2025-10-26
 * @author: liuxu
 */
// @Component
public class Test02VectorStore implements CommandLineRunner {

    @Autowired
    VectorStore vectorStore;


    @Override
    public void run(String... args) throws Exception {
        // Document 会自动进行向量化处理
        List<Document> documents = List.of(
                new Document("Spring AI 太棒了！！Spring AI 太棒了！！Spring AI 太棒了！！Spring AI 太棒了！！Spring AI 太棒了！！", Map.of("元数据1", "元数据1")),
                new Document("世界很大，而救赎就在下一个转角"),
                new Document("你向前走，面对的是过去；你转过身，朝向的是未来。", Map.of("元数据2", "元数据2"))
        );

        // 将这些文件添加到 Redis 中
        vectorStore.add(documents);

        // 检索与查询内容相似的文档
        List<Document> results = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("Spring") // 1. 查询内容
                        .topK(5) // 2. 相似度最高的前五个
                        .build());

        System.out.println("results===》" + results);
        List<Document> result2 = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query("世界")
                        .topK(5)
                        .similarityThreshold(0.8)
                        .build()
        );

        System.out.println("results2===》" + result2);

    }
}
