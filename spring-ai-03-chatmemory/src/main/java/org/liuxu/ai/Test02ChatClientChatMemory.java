package org.liuxu.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 聊天客户端中的使用聊天记忆
 *
 * @date: 2025-10-23
 * @author: liuxu
 */
// @Component
public class Test02ChatClientChatMemory implements ApplicationRunner {

    @Autowired
    private JdbcChatMemoryRepository jdbcChatMemoryRepository;

    @Autowired
    private DeepSeekChatModel chatModel;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 聊天存储
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository)// 指定聊天存储的方式
                .build();

        // 聊天记忆顾问
        // MessageChatMemoryAdvisor：此顾问使用提供的实现来管理对话内存ChatMemory。每次交互时，它都会从内存中检索对话历史记录，并将其作为消息集合包含在提示中。
        MessageChatMemoryAdvisor memoryAdvisor = MessageChatMemoryAdvisor
                .builder(chatMemory).build();

        // 聊天客户端
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultAdvisors(memoryAdvisor) // 指定来聊天记忆顾问
                .build();


        // ====使用====
        String conversationId = "007";
        String content = chatClient.prompt()
                .user("我现在12岁了，我有编程的资格吗？")
                .advisors(advisorSpec -> {
                    // // 设置 从上下文中检索聊天内存对话 ID 的键
                    advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId);
                })
                .call()
                .content();
        System.out.println("====>" + content);

        String content1 = chatClient.prompt()
                .user("我现在多少岁？")
                .advisors(advisorSpec -> {
                    // // 设置 从上下文中检索聊天内存对话 ID 的键
                    advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId);
                })
                .call()
                .content();
        System.out.println("============>" + content1);



    }


}
