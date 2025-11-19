package org.liuxu.ai;

import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * 测试JDBC存储聊天记录
 *
 * @date: 2025-10-21
 * @author: liuxu
 */
// @Component
public class Test01InMemoryChatMemoryRepository implements CommandLineRunner {

    // 文字模型
    @Autowired
    DeepSeekChatModel chatModel;

    // 内存存储聊天记录
    // @Autowired
    // ChatMemoryRepository chatMemoryRepository;

    @Autowired
    JdbcChatMemoryRepository chatMemoryRepository;

    /*
    Spring AI 会自动配置一个ChatMemoryBean，供您在应用程序中直接使用。默认情况下，它使用内存存储库来存储消息（InMemoryChatMemoryRepository）
     */
    // @Autowired
    // ChatMemory chatMemory;

    //  手动创建
    // ChatMemoryRepository repository = new InMemoryChatMemoryRepository()

    @Override
    public void run(String... args) throws Exception {
        // 默认使用 HsqldbChatMemoryRepositoryDialect 操作数据库存储聊天记录
        // JdbcChatMemoryRepository.builder().dialect(new HsqldbChatMemoryRepositoryDialect())
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(chatMemoryRepository)
                .maxMessages(10) // 最大消息数：当消息数量超过最大值时，较旧的消息将被删除，同时保留系统消息。
                .build();

        String userInput = "杨过的父亲跟郭大侠什么关系？";

        String conversationId = UUID.randomUUID().toString();
        // 1. 生成唯一对话 ID（若前端未传入，首次对话时创建）
        if (conversationId == null || conversationId.isEmpty()) {
            conversationId = UUID.randomUUID().toString(); // 示例：用 UUID 作为对话 ID
        }

        // 2. 添加用户消息到内存（自动关联 conversationId）
        UserMessage userMessage = new UserMessage(userInput);
        chatMemory.add(conversationId, userMessage);

        // 3. 获取该对话的历史消息（自动按 conversationId 查询）
        Prompt prompt = new Prompt(chatMemory.get(conversationId));

        // 4. 调用模型，获取助手回复
        String assistantReply = chatModel.call(prompt).getResult().getOutput().getText();

        // 5. 添加助手回复到内存（自动关联 conversationId）
        AssistantMessage assistantMessage = new AssistantMessage(assistantReply);
        chatMemory.add(conversationId, assistantMessage);

        // 返回结果和对话 ID（前端需保存 conversationId，用于后续对话关联）
        System.out.println("对话ID：" + conversationId + "\n助手回复：" + assistantReply);

    }
}
