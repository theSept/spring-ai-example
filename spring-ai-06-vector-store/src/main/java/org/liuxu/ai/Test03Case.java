package org.liuxu.ai;

import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 使用向量模型解析，将转换后的浮点数组存放在redis中，最后在redis中查询
 *
 * @date: 2025-10-26
 * @author: liuxu
 */
@Component
public class Test03Case implements CommandLineRunner {

    /**
     * 向量模型
     */
    @Autowired
    private ZhiPuAiEmbeddingModel embeddingModel;

    /**
     * 向量存储操作
     */
    @Autowired
    VectorStore vectorStore;


    @Override
    public void run(String... args) throws Exception {
        String text = "世界很大，而救赎就在下一个转角";
        String text2 = "你向前走，面对的是过去；你转过身，朝向的是未来。";

        List<Document> documents = new ArrayList<>(2);
        // 因为 SpringAI 集成的 zhipuai 目前不支持批量向量，就循环处理了

        // 一. 将文档转换成向量数据
        for (String tx : List.of(text, text2)) {
            // 向量请求准备需要转换的文档
            EmbeddingRequest embeddingRequest = new EmbeddingRequest(
                    List.of(tx),
                    ZhiPuAiEmbeddingOptions.builder().model(ZhiPuAIChatModel.EMBEDDING_3.value).build()
            );
            // 文本向量化：将文档内容转换成向量数据
            EmbeddingResponse response = embeddingModel.call(embeddingRequest);
            // 转换后的浮点数组
            float[] embeddingFloat = response.getResult().getOutput();

            // 转换成Document，准备存入向量数据库，设置 embedding 属性为向量值，如果没有会自动调用向量大模型转换向量数据再存储。
            Document embedding = new Document(tx, Map.of("embedding", embeddingFloat));
            documents.add(embedding);
            System.out.printf("%s 处理完成: embedding=> %s\n", tx, embedding);
        }


        // 二. 存入redis实现的向量数据库中
        vectorStore.add(documents);

        // 三. 查询向量数据库
        SearchRequest searchRequest = SearchRequest.builder()
                .query("世界") // 查询条件
                .topK(5) // 匹配度最高的前5条记录
                .build();
        vectorStore.similaritySearch(searchRequest).forEach(System.out::println);
        // Document{id='7ca5f2e4-9e8b-4275-98c0-479347b1c506', text='世界很大，而救赎就在下一个转角', media='null', metadata={distance=0.24102867, vector_score=0.24102867}, score=0.7589713335037231}
        // Document{id='a2eac291-850b-47d2-aa8a-caa5e418a41c', text='你向前走，面对的是过去；你转过身，朝向的是未来。', media='null', metadata={distance=0.32203877, vector_score=0.32203877}, score=0.6779612302780151}

    }
}
