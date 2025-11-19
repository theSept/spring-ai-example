package org.liuxu.ai;

import org.liuxu.ai.zhipu.ZhiPuAIChatModel;
import org.springframework.ai.embedding.EmbeddingOptions;
import org.springframework.ai.embedding.EmbeddingOptionsBuilder;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingOptions;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * zhipuai 向量模型
 *
 * @date: 2025-10-21
 * @author: liuxu
 */
@Component
public class Test03_ZHIPUAI_Embedding implements ApplicationRunner {

    private final ZhiPuAiEmbeddingModel embeddingModel;

    public Test03_ZHIPUAI_Embedding(ZhiPuAiEmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        // 向量请求
        EmbeddingRequest embeddingRequest = new EmbeddingRequest(List.of("你好，世界"),// 需要量化的数据
                ZhiPuAiEmbeddingOptions.builder()
                        .model(ZhiPuAIChatModel.EMBEDDING_2.value) // 运行时动态选择模型
                        .build()
        );
        EmbeddingResponse response = embeddingModel.call(embeddingRequest);
        System.out.println(response);
        System.out.println("===》" + response.getResult()); // {embedding=<has data>, index=0}


    }
}
