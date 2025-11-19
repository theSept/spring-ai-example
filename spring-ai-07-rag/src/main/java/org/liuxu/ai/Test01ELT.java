package org.liuxu.ai;

import org.springframework.ai.document.Document;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.reader.JsonReader;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.writer.FileDocumentWriter;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * RAG的ELT管道
 * <p>
 * 提取、转换和加载 (ETL) 框架是检索增强生成 (RAG) 用例中数据处理的支柱。
 * <p>
 * ETL 管道协调从原始数据源到结构化向量存储的流程，确保数据采用 AI 模型检索的最佳格式。
 * <p>
 * RAG 用例是利用文本从数据中检索相关信息来增强生成模型的能力，从而提高生成输出的质量和相关性。
 * <p>
 * 参考： https://docs.spring.io/spring-ai/reference/api/etl-pipeline.html
 *
 * @date: 2025-10-29
 * @author: liuxu
 */
// @Component
public class Test01ELT implements CommandLineRunner {

    /*
    三个大组件：
    文档阅读器： DocumentReader 负责将文件读取出来
    文档转换器： DocumentTransformer  负责将读取出来的内容进行关键字转换或者转换成其他适合大模型分析的格式
    文档写入器： DocumentWriter   最后将转换好的数据写入向量数据库中
     */


    @Autowired
    private ResourceLoader resourceLoader;

    @Override
    public void run(String... args) throws Exception {

        // List<Document> documents = testJsonReader("classpath:ERRORCode.json");

        // 读取
        List<Document> documents = testTextReader("en400_v1.txt");
        // 转换
        List<Document> documents1 = splitCustomized(documents);
        System.out.println(documents1);
        // 写入
        testVectorStore(documents1);


    }
    // ======================================== 写入存储 ====================================
    // ======================================== 写入存储 ====================================
    // ======================================== 写入存储 ====================================

    // ======================================== 1.文件存储 ====================================
    public void writeDocuments(List<Document> documents) {
        // fileName：要写入文档的文件名。
        // withDocumentMarkers是否在输出中包含文档标记（默认值：false）。
        // metadataMode：指定要写入文件的文档内容（默认值：MetadataMode.NONE）。
        // append：如果为真，数据将写入文件末尾而不是开头（默认值：false）。
        FileDocumentWriter writer = new FileDocumentWriter("output.txt", true, MetadataMode.ALL, false);
        writer.accept(documents);
    }

    // ======================================== 2.矢量存储 ===================================
    @Autowired
    private VectorStore vectorStore; // 向量存储操作

    private void testVectorStore(List<Document> documents) {
        vectorStore.add(documents);
    }


    // ======================================== 转换读取的文档内容 ====================================
    // ======================================== 转换读取的文档内容 ====================================
    // ======================================== 转换读取的文档内容 ====================================

    // ======================================== 1. 文本分割器 ====================================
    public List<Document> splitDocuments(List<Document> documents) {
        TokenTextSplitter splitter = new TokenTextSplitter();
        return splitter.apply(documents);
    }

    public List<Document> splitCustomized(List<Document> documents) {
        //  chunkSize： 每个文本块的目标大小
        //  minChunkSizeChars：每个文本块的最小长度（以字符为单位）
        //  minChunkLengthToEmbed： 要包含的数据块的最小长度（默认值：5）
        //  maxNumChunks：从文本生成的最大块数（默认值：10000）。
        //  keepSeparator：是否在数据块中保留分隔符（如换行符）（默认值：true）。
        TokenTextSplitter splitter = new TokenTextSplitter(1000, 400, 10, 5000, true);
        return splitter.apply(documents);
    }

    // ======================================== 2. 关键字元数据丰富器 ====================================
    @Autowired
    private ZhiPuAiChatModel chatModel;

    List<Document> enrichDocuments(List<Document> documents) {
        KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
                .keywordCount(5)
                .build();

        // 或者使用自定义模板
        // KeywordMetadataEnricher enricher = KeywordMetadataEnricher.builder(chatModel)
        //         .keywordsTemplate(YOUR_CUSTOM_TEMPLATE)
        //         .build();

        return enricher.apply(documents);
    }


    // ======================================== 读取文档 ====================================
    // ======================================== 读取文档 ====================================
    // ======================================== 读取文档 ====================================
    // 测试JSONReader
    private List<Document> testJsonReader(String classpath) {
        /*
        它JsonReader使用 Jackson 进行 JSON 解析。

        它可以通过使用数组流来有效地处理大型 JSON 文件。

        如果指定了多个键jsonKeysToUse，则内容将是这些键对应的值的连接。

        jsonKeysToUse读取器很灵活，可以通过自定义 ` and`来适应各种 JSON 结构JsonMetadataGenerator。
         */
        Resource errorCodeResource = resourceLoader.getResource(classpath);
        JsonReader jsonReader = new JsonReader(errorCodeResource, "info"); // 指定读取 info 这个键的内容

        List<Document> documents = jsonReader.get();
        Document document = documents.get(0);
        System.out.println(document);

        return documents;
    }

    // 测试文本读取器
    private List<Document> testTextReader(String filename) {
        /*
        TextReader会将整个文件内容读入内存，因此可能不适合处理非常大的文件。
        如果您需要将文本分割成更小的段落，可以TokenTextSplitter在阅读文档后使用文本分割器：
         */
        Resource errorCodeResource = resourceLoader.getResource("classpath:" + filename);
        TextReader textReader = new TextReader(errorCodeResource);
        textReader.getCustomMetadata().put("fileName", filename); // 再当前读取的数据中设置读取的文件名称
        List<Document> documentList = textReader.read();

        // TokenTextSplitter 文本分割
        // List<Document> splitDocuments  = new TokenTextSplitter().apply(documentList);

        return documentList;
        /*
        Document{id='4450d004-f0df-45f0-9f3c-18f7fc4b2dcc', text='00000   正常
        00002   删除
        00003   禁用
        A0500   系统异常
        A0501   账号不存在
        A0502   密码错误
        A0503   账号被禁用
        A0504   账号被删除', media='null', metadata={charset=UTF-8, fileName=en400_v1.txt, source=en400_v1.txt}, score=null}
                 */


    }

}
