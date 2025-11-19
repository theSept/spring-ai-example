package org.liux.ai;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekAssistantMessage;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.boot.CommandLineRunner;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 测试 deepseek 推理模型
 * 以流式响应的处理
 */

// @Component
public class Test02Runner_StreamResponse implements CommandLineRunner {
    private final DeepSeekChatModel chatModel;

    public Test02Runner_StreamResponse(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }

    private final Object lock = new Object();

    @Override
    public void run(String... args) throws Exception {
        deepSeekReasonerMultiRoundExample();

    }


    // 推理模型多轮对话:
    // 多轮对话不要携带每次的推理过程，只需要带上之前的问题和回复 + 上本次的问题，并且回复存入到助理消息（AssistantMessage）

    public void deepSeekReasonerMultiRoundExample() {
        List<Message> messages = new ArrayList<>();
        // 用户消息
        messages.add(new SystemMessage("你的回复必须简洁，严格控制在100字以内，超出则自动截断"));
        messages.add(new UserMessage("9.11 和 9.8，哪个更大？"));
        DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
                .model(DeepSeekApi.ChatModel.DEEPSEEK_REASONER.getValue()) // 指定推理大模型
                .build();

        // 封装提示词（消息+提示词）
        Prompt prompt = new Prompt(messages, promptOptions);
        ChatResponse response = chatModel.call(prompt);

        // 处理推理大模型响应的结果
        DeepSeekAssistantMessage deepSeekAssistantMessage = (DeepSeekAssistantMessage) response.getResult().getOutput();
        // 推理的过程内容
        String reasoningContent = deepSeekAssistantMessage.getReasoningContent();
        System.out.println("111 过程:" + reasoningContent);
        // 推理最终的结果
        String text = deepSeekAssistantMessage.getText();
        System.out.println("111 结果:" + text);

        // 准备进行二次聊天，注意将 前面的回复存入助理消息，不要加入到用户消息或者将推理过程加入进来
        messages.add(new AssistantMessage(Objects.requireNonNull(text)));
        // 准备第二次聊天的用户消息
        messages.add(new UserMessage("把大象装进冰箱需要几步？"));
        // 第二次给到AI的提示词（提示词+上下文消息）
        Prompt prompt2 = new Prompt(messages, promptOptions);
        ChatResponse response2 = chatModel.call(prompt2);

        // 处理推理模型的结果
        DeepSeekAssistantMessage deepSeekAssistantMessage2 = (DeepSeekAssistantMessage) response2.getResult().getOutput();
        String reasoningContent2 = deepSeekAssistantMessage2.getReasoningContent();
        System.out.println("222 推理过程：" + reasoningContent2);
        System.out.println("222 结果：" + deepSeekAssistantMessage2.getText());
    }


    // 推理模型（deepseek-reasoner）
    public void deepSeekReasonerExample() {
        DeepSeekChatOptions promptOptions = DeepSeekChatOptions.builder()
                .model(DeepSeekApi.ChatModel.DEEPSEEK_REASONER.getValue())
                .build();
        Prompt prompt = new Prompt("9.11 和 9.8，哪个更大", promptOptions);
        ChatResponse response = chatModel.call(prompt);

        // 获取deepseek-reasoner生成的CoT内容，仅在使用deepseek-reasoner模型时可用
        DeepSeekAssistantMessage deepSeekAssistantMessage = (DeepSeekAssistantMessage) response.getResult().getOutput();
        // 推理的过程：getReasoningContent
        String reasoningContent = deepSeekAssistantMessage.getReasoningContent();
        // 结果：getText
        String text = deepSeekAssistantMessage.getText();
        System.out.println("reasoningContent==》" + reasoningContent);
        System.out.println("text==》" + text);
    }


    // 前缀补全，输出特点格式的时候
    private void testPreFix() {
        // 聊天前缀补全
        String message = "来个for循环，Java代码实现";

        UserMessage userMessage = new UserMessage(message);
        Message assistantMessage = DeepSeekAssistantMessage.prefixAssistantMessage("```java\n");
        Prompt prompt = new Prompt(List.of(userMessage, assistantMessage), ChatOptions.builder().stopSequences(List.of("\\n```")).build());
        ChatResponse response = chatModel.call(prompt);
        String text = response.getResult().getOutput().getText();
        System.out.println(text);
    }

    // ================ 样本控制器（自动配置） ==============
    // 测试完全响应
    private void testResponse() {
        // 等待完全响应
        String call = chatModel.call(UserMessage.builder().text("请说下杨过的母亲是谁").build());
        System.out.println(call);
    }

    // 测试处理流式响应
    private void testFluxResponse() throws InterruptedException {
        // 流式输出
        chatModel.stream(UserMessage.builder().text("请说下杨过的母亲是谁").build())
                // 处理流：转换每次响应的流
                .map(resp -> new String(resp.getBytes(), StandardCharsets.UTF_8))
                // 订阅和处理
                .subscribe(msg -> System.out.print(msg), // 处理每次的流
                        error -> System.out.println("出现错误" + error.getMessage()), // 出现异常时执行
                        () -> {
                            synchronized (lock) {
                                lock.notify(); // 最终处理完毕后执行
                            }
                        }
                );

        // 线程等待
        synchronized (lock) {
            lock.wait();
        }

        System.out.println("========输出结束====");
    }


}
