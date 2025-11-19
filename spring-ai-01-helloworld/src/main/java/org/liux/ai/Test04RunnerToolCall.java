package org.liux.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.boot.CommandLineRunner;

import java.util.function.Function;

/**
 * 工具调用 --- 函数作为工具 -- 编程规范
 *
 * @date: 2025-10-14
 * @author: liuxu
 */
// @Component
public class Test04RunnerToolCall implements CommandLineRunner {
    private final DeepSeekChatModel chatModel;

    public Test04RunnerToolCall(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public void run(String... args) throws Exception {


        // 构建工具
        ToolCallback toolCallback = FunctionToolCallback
                .builder("currWeather", new WeatherService()) // 工具的名称，工具实例
                .description("获取指定地点的天气情况") // 工具的描述
                .inputType(WeatherRequest.class) // 工具的入参类型
                // .toolMetadata(ToolMetadata.builder().returnDirect(true).build()) // 指定直接返回工具的返回值
                .build();

        // testChatClientCreate(toolCallback);


        // 添加默认的工具
        // testAddDefault(toolCallback);

        // 添加工具ChatModel
        testAddTool2(toolCallback);


    }


    // 添加工具ChatModel
    private void testAddTool2(ToolCallback tool) {
        ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder()
                .toolCallbacks(tool)
                .build();

        Prompt prompt = new Prompt("北京的天气如何？摄氏度", chatOptions);

        ChatResponse response = chatModel.call(prompt);
        System.out.println(response.getResult().getOutput().getText());
    }


    // 添加默认工具ChatClient
    private void testAddDefault(ToolCallback toolCallback) {
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultToolCallbacks(toolCallback)
                .build();

        String content = chatClient.prompt("北京的天气如何？摄氏度")
                .call().content();
        System.out.println(content);
    }


    // 添加工具ChatClient 编程规范方法
    private void testChatClientCreate(ToolCallback toolCallback) {
        String content = ChatClient.create(chatModel)
                .prompt("北京的天气如何？摄氏度")
                .toolCallbacks(toolCallback)
                .call()
                .content();

        System.out.println(content);
    }


    // 函数作为工具
    public static class WeatherService implements Function<WeatherRequest, WeatherResponse> {
        public WeatherResponse apply(WeatherRequest request) {
            return new WeatherResponse(45.3, Unit.C);
        }
    }

    public enum Unit {C, F}

    public record WeatherRequest(String location, Unit unit) {
    }

    public record WeatherResponse(double temp, Unit unit) {
    }

}
