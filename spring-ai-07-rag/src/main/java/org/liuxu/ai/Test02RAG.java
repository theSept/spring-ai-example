package org.liuxu.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingModel;
import org.springframework.ai.zhipuai.ZhiPuAiEmbeddingOptions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 检索增强生成
 *
 * @date: 2025-10-29
 * @author: liuxu
 */
@Component
public class
Test02RAG implements ApplicationRunner {


    @Value("classpath:en400_v1.txt")
    private Resource resource;

    @Autowired
    private ResourceLoader resourceLoader;

    // 文本大模型
    @Autowired
    private ZhiPuAiChatModel chatModel;

    // 向量大模型
    @Autowired
    private ZhiPuAiEmbeddingModel embeddingModel;

    // 向量存储器（存储向量化后的数据）
    @Autowired
    private VectorStore vectorStore;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Resource document = resourceLoader.getResource("classpath:ERRORCode.json");
        // JsonReader jsonReader = new JsonReader(document, "info");
        // List<Document> documents = jsonReader.get();
        TextReader textReader = new TextReader(resourceLoader.getResource("classpath:en400_v1.txt"));
        textReader.getCustomMetadata().put("filename", "en400_v1.txt");
        List<Document> documents = textReader.get();


        // 1. 先将文档向量化
        // 使用生成式人工智能模型从文档内容中提取关键词并将其添加为元数据
        KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
                .keywordCount(5)
                .build();
        List<Document> documents1 = enricher.apply(documents);

        // 2. 再将向量后的浮点数组存放redis-stack中
        vectorStore.add(documents1);

        // 用提问时候检索向量数据库
        // 执行检索增强生成

        Advisor retrievalAugmentationAdvisor = RetrievalAugmentationAdvisor.builder()
                // .queryTransformers(RewriteQueryTransformer.builder().build())
                .documentRetriever(VectorStoreDocumentRetriever.builder()
                        .similarityThreshold(0.80)
                        .vectorStore(vectorStore)
                        .build())
                .build();


        String answer = ChatClient.builder(chatModel)
                .build()
                .prompt()
                .advisors(retrievalAugmentationAdvisor)
                .system("你是一个运维工程师，咨询你相关的错误编码对应的描述是什么？没有则回复不存在")
                .user("A0502 是什么？")
                .call()
                .content();


        System.out.println("============>" + answer);

        // 拿到相关的数据后组装提示词


        // 最后一并给到大模型进行优化回答
    }

    private ChatClientResponse getChatClientResponse() {
        var qA = QuestionAnswerAdvisor.builder(vectorStore)
                // 匹配度阈值0.8 并返回前6条最佳的结果
                .searchRequest(SearchRequest.builder().similarityThreshold(0.8d).topK(3).build())
                .build();

        ChatClientResponse response = ChatClient.builder(chatModel)
                .build()
                .prompt().system("你是一个运维工程师，咨询你相关的错误编码对应的描述是什么？没有则回复不存在")
                .user("A0502 是什么？")
                .advisors(qA)
                .call()
                .chatClientResponse();
        return response;
    }
}
