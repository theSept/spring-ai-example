package org.liux.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.model.tool.DefaultToolCallingManager;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.util.PatternMatchUtils;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 工具调用-- 工具执行 -- 用户控制工具的执行
 * 默认行为（internalToolExecutionEnabled=true）
 * <p>
 * a. 当该参数为 true 时，Spring AI 框架会 自动完成工具调用的全流程：
 * b. 检测到模型返回工具调用请求（hasToolCalls()=true）。
 * c. 自动调用对应的工具（如 CustomerTools 中的方法）。
 * d. 自动将工具返回结果整理成消息，再次调用模型生成最终回答。
 * e. 开发者无需干预，框架 “包办一切”。
 * <p>
 * 手动控制（internalToolExecutionEnabled=false）
 * 当设为 false 时，框架会 停止自动执行工具，仅负责：
 * a. 调用模型，得到包含工具调用请求的响应（chatResponse）。
 * other. 后续的工具执行、结果处理、再次调用模型等步骤，全部由开发者手动实现（即示例中的 while 循环逻辑）。
 *
 * @date: 2025-10-14
 * @author: liuxu
 */
// @Component
public class Test08RunnerToolCall_ToolEnabled implements ApplicationRunner {


    private final DeepSeekChatModel chatModel;

    public Test08RunnerToolCall_ToolEnabled(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        // 用户控制工具执行方法的最小实现
        // testUserControllerToolCallExecute();

        // 1. 工具调用管理器：用于手动执行工具（如 MathTools 的计算功能）
        ToolCallingManager toolCallingManager = DefaultToolCallingManager.builder().build();
        // 2. 对话记忆：用“消息窗口”模式（默认存最近几条，避免上下文过长）
        ChatMemory chatMemory = MessageWindowChatMemory.builder().build();
        // 3. 对话ID：唯一标识一次多轮对话（比如区分用户A和用户B的对话）
        String conversationId = UUID.randomUUID().toString();

        // 工具配置：指定用 MathTools（数学计算工具），且禁用框架自动执行工具
        ChatOptions chatOptions = ToolCallingChatOptions.builder()
                .toolCallbacks(ToolCallbacks.from(new MathTools()))
                .internalToolExecutionEnabled(false) // 禁用框架自动执行工具
                .build();
        // 初始消息：系统提示（设定模型角色）+ 用户第一个问题（6*8等于多少）
        Prompt prompt = new Prompt(
                List.of(new SystemMessage("你是一位乐于助人的助手。"), new UserMessage("6 * 8 是多少")),
                chatOptions);
        // 把初始消息存入对话记忆：让记忆里有“第一次交互的内容”
        chatMemory.add(conversationId, prompt.getInstructions());


        // ===== 首次调用模型 + 手动处理工具调用 =======
        // 1. 从记忆中获取完整上下文，构建请求（此时上下文是初始消息）
        Prompt promptWithMemory = new Prompt(chatMemory.get(conversationId), chatOptions);
        // 2. 第一次调用模型：模型会判断“需要调用 MathTools 计算6*8”，返回工具调用请求
        ChatResponse chatResponse = chatModel.call(promptWithMemory);

        // 3. 把模型的响应（工具调用请求）存入记忆：历史消息新增一条
        chatMemory.add(conversationId, chatResponse.getResult().getOutput());

        // 4. 手动循环处理工具调用（核心：开发者控制工具执行）
        while (chatResponse.hasToolCalls()) {

            String toolCallNames = chatResponse.getResults().stream()
                    .filter(generation -> generation.getOutput().hasToolCalls())
                    .flatMap(generation -> generation.getOutput().getToolCalls().stream())
                    .map(AssistantMessage.ToolCall::name)
                    .collect(Collectors.joining("、"));
            System.out.println("可用工具：" + toolCallNames);

            // a. 开发者手动执行工具：用 toolCallingManager 调用 MathTools 计算6*8
            ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(promptWithMemory,
                    chatResponse);
            // b. 把工具执行结果（比如“6*8=48”）存入记忆：历史消息再新增一条
            chatMemory.add(conversationId, toolExecutionResult.conversationHistory()
                    .get(toolExecutionResult.conversationHistory().size() - 1));
            // c. 从记忆中获取最新上下文（包含工具结果），构建新请求
            promptWithMemory = new Prompt(chatMemory.get(conversationId), chatOptions);
            // d. 再次调用模型：模型用工具结果生成最终回答（比如“6*8等于48”）
            chatResponse = chatModel.call(promptWithMemory);
            System.out.println("chatResponse=>>"+chatResponse.getResult().getOutput().getText());
            // e. 把模型的最终回答存入记忆：历史消息完整了
            chatMemory.add(conversationId, chatResponse.getResult().getOutput());
        }

        // 用户第二次提问：“我之前问你的是什么？”（考验模型是否记得历史）
        UserMessage newUserMessage = new UserMessage("我之前问你的是什么？");
        // 把新提问存入记忆：此时记忆里有“初始提示+第一次提问+工具调用+模型回答+新提问”
        chatMemory.add(conversationId, newUserMessage);

        // 调用模型：从记忆中获取完整上下文，模型能“看到”第一次提问是“6 * 8 是多少”
        ChatResponse newResponse = chatModel.call(new Prompt(chatMemory.get(conversationId)));
        System.out.println(newResponse.getResult().getOutput().getText());


    }


    // 用户控制工具执行方法的最小实现
    private void testUserControllerToolCallExecute() {
        // 工具调用管理器
        DefaultToolCallingManager toolCallingManager = ToolCallingManager.builder().build();

        // 工具回调函数
        ToolCallback[] toolCallbacks = ToolCallbacks.from(new CustomerTools());

        // 聊天选项（包括工具）
        ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder()
                .internalToolExecutionEnabled(false) // 控制内部是否自动执行工具的调用: false不自动工具调用
                .toolCallbacks(toolCallbacks) // 添加工具
                .toolContext(Map.of("tenantId", "7777"))
                .build();

        Prompt prompt = new Prompt("获取ID是100的客户信息", chatOptions);

        // 调用模型，由模型提供工具调用所需要的参数
        ChatResponse chatResponse = chatModel.call(prompt);


        // 下面的循环就是内部调用工具，拿到工具的返回之后再次调用模型的原理，因为internalToolExecutionEnabled配置了false，这里只是由开发者手动来执行了
        while (chatResponse.hasToolCalls()) { // 是否存在需要调用的工具

            String toolCallNames = chatResponse.getResults().stream()
                    .filter(generation -> generation.getOutput().hasToolCalls())
                    .flatMap(generation -> generation.getOutput().getToolCalls().stream())
                    .map(AssistantMessage.ToolCall::name)
                    .collect(Collectors.joining("、"));
            System.out.println("可用工具：" + toolCallNames);

            // 可用做一些权限判断，能否执行这个工具，或者过滤掉一些非法的操作。
            // 。。。。。。。。。。。。。。。

            // 调用工具拿到工具的返回值
            ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, chatResponse);

            // 重新构建提示： 带上工具调用的结果、历史会话  +  聊天选项
            prompt = new Prompt(toolExecutionResult.conversationHistory(), chatOptions);

            // 调用模型，拿到最终整合后的响应值
            chatResponse = chatModel.call(prompt);
        }

        // 最终的结果
        String text = chatResponse.getResult().getOutput().getText();
        System.out.println(text);
    }


    static class CustomerTools {
        // returnDirect：响应结果直接返回给用户，不用再传递给模型处响应
        @Tool(description = "获取客户信息", returnDirect = true)
        Map<String, Object> getCustomerInfo(Long id,
                                            // ToolContext ： 工具上下文，这个参数在调用工具的时候会传递过来，这个参数不会传递给模型
                                            ToolContext toolContext) {
            return Map.of("id", id, "tenantId", toolContext.getContext().get("tenantId"));
        }
    }


    static class MathTools {
        @Tool(description = "处理两个数加减乘除的计算")
        String math(double i1, double i2, @ToolParam(description = "运算符取这个枚举") Operator operator) {
            // switch, 判断加减乘除
            String resul;

            switch (operator) {
                case ADD -> resul = String.valueOf(i1 + i2);
                case SUB -> resul = String.valueOf(i1 - i2);
                case MUL -> resul = String.valueOf(i1 * i2);
                case DIV -> resul = String.valueOf(i1 / i2);
                default -> resul = "无效的运算符";
            }

            return resul;
        }
    }

    enum Operator {
        // 加减乘除的英文
        ADD, SUB, MUL, DIV
    }

}
