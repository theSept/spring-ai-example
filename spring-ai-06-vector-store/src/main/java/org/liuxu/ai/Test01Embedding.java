package org.liuxu.ai;

import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 向量模型调用
 *
 * @date: 2025-10-26
 * @author: liuxu
 */
// @Component
public class Test01Embedding implements ApplicationRunner {

    @Autowired
    private ZhiPuAiEmbeddingModel embeddingModel;


    @Override
    public void run(ApplicationArguments args) throws Exception {

        var embeddingRequest = new EmbeddingRequest(
                List.of("世界您好", "世界很大，救赎近在咫尺"),
                ZhiPuAiEmbeddingOptions.builder().model(ZhiPuAIChatModel.EMBEDDING_3.value)
                        .build());
        EmbeddingResponse embeddingResponse = embeddingModel.call(embeddingRequest);
        System.out.println("向量响应====>" + embeddingResponse.getResult().getOutput());

    }
}
