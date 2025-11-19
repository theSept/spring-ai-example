package org.liuxu.ai;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 聊天模型中使用聊天记忆功能
 *
 * @date: 2025-10-23
 * @author: liuxu
 */
@Component
public class Test03ChatModelChatMemory implements CommandLineRunner {

    @Autowired
    private DeepSeekChatModel chatModel;

    @Autowired
    private JdbcChatMemoryRepository jdbcChatMemoryRepository;


    @Override
    public void run(String... args) throws Exception {
        // Create a memory instance
        ChatMemory chatMemory = MessageWindowChatMemory.builder().build();
        String conversationId = "007";

        // First interaction
        UserMessage userMessage1 = new UserMessage("我的名字是詹姆斯·邦德。");
        chatMemory.add(conversationId, userMessage1);
        ChatResponse response1 = chatModel.call(new Prompt(chatMemory.get(conversationId)));
        chatMemory.add(conversationId, response1.getResult().getOutput());

        // Second interaction
        UserMessage userMessage2 = new UserMessage("我叫什么名字？");
        chatMemory.add(conversationId, userMessage2);
        ChatResponse response2 = chatModel.call(new Prompt(chatMemory.get(conversationId)));
        chatMemory.add(conversationId, response2.getResult().getOutput());

        System.out.println("========》" + response2.getResult().getOutput().getText());
    }
}
