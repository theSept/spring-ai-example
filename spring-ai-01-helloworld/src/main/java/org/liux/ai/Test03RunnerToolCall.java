package org.liux.ai;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.definition.ToolDefinition;
import org.springframework.ai.tool.method.MethodToolCallback;
import org.springframework.ai.tool.support.ToolDefinitions;
import org.springframework.ai.util.json.schema.JsonSchemaGenerator;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 工具调用-- 方法作为工具
 *
 * @date: 2025-10-13
 * @author: liuxu
 */
// @Component
public class Test03RunnerToolCall implements CommandLineRunner {

    private final DeepSeekChatModel chatModel;

    public Test03RunnerToolCall(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public void run(String... args) throws Exception {


        // testCurrentDataTime();

        // 你能提前 10 分钟设置一个闹钟吗？
        // testSetDataTime();

        // statementAddTool();

        // addTool2();
    }


    // 编程式规范定义工具
    private void addTool2() {
        Method method = ReflectionUtils.findMethod(DateTimeTools.class, "getCurrentDateTime");
        // ToolDefinition from = ToolDefinitions.from(method); //（已标记注解的情况下可使用） 快速根据方法的@Tool注解生成工具的定义实例
        System.out.println("方法==>" + method.getName());
        MethodToolCallback methodToolCallback = MethodToolCallback.builder()
                .toolDefinition(ToolDefinitions.builder(method)
                        .name("getCurrentDateTime") // 工具的名称。如果未提供，则使用方法名称。
                        .description("获取用户所在时区的当前日期和时间") // 工具的描述 对于模型理解工具的用途及其使用方法至关重要
                        // .inputSchema(JsonSchemaGenerator.generateForMethodInput(method)) // 工具输入参数的 JSON 数据结构
                        .build())
                .toolMethod(method) // 工具方法的实例。必需
                .toolObject(new DateTimeTools()) // 包含工具方法的对象实例。如果方法是静态的，则可以省略此参数。
                .build();

        String content = ChatClient.create(chatModel)
                .prompt("现在是几点？")
                .toolCallbacks(methodToolCallback)
                .call()
                .content();
        System.out.println(content);
    }


    // 声明式添加默认工具 ------ ChatModel 添加工具
    private void statementAddTool() {
        ToolCallback[] dateTimeTool = ToolCallbacks.from(new DateTimeTools());
        ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder()
                .toolCallbacks(dateTimeTool)
                .build();

        // 提示词 + 工具选项
        Prompt prompt = new Prompt("现在是几点？", chatOptions);
        ChatResponse response = chatModel.call(prompt);

        // AssistantMessage [messageType=ASSISTANT, toolCalls=[], textContent=现在是北京时间 2025年10月14日 星期二 上午11点32分40秒。, reasoningContent=null, prefix=null, metadata={finishReason=STOP, index=0, role=ASSISTANT, id=0044366c-d01f-4412-8d8c-96f239904791, messageType=ASSISTANT}]
        System.out.println("getOutput====》" + response.getResult().getOutput());
        // Generation[assistantMessage=AssistantMessage [messageType=ASSISTANT, toolCalls=[], textContent=现在是北京时间 2025年10月14日 星期二 上午11点32分40秒。, reasoningContent=null, prefix=null, metadata={finishReason=STOP, index=0, role=ASSISTANT, id=0044366c-d01f-4412-8d8c-96f239904791, messageType=ASSISTANT}], chatGenerationMetadata=DefaultChatGenerationMetadata[finishReason='STOP', filters=0, metadata=0]]
        System.out.println("getResult====>" + response.getResult());

        System.out.println(response.getResult().getOutput().getText());
    }

    // 使用声明式规范方法时，可以ChatClient.Builder通过将工具类实例传递给defaultTools()方法添加默认工具。
    // 如果同时提供了默认工具和运行时工具，则运行时工具将完全覆盖默认工具。
    // ChatClient 添加默认工具
    private void testDefaultTool() {
        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultTools(new DateTimeTools())
                .build();
    }


    // 测试设置 你能提前 10 分钟设置一个闹钟吗？
    private void testSetDataTime() {
        String content = ChatClient.create(chatModel)
                .prompt("你能按当前时间提前 10 分钟设置一个闹钟吗？")
                .tools(new DateTimeTools())
                .call()
                .content();
        System.out.println(content);
    }

    // 测试当前时间
    private void testCurrentDataTime() {
        String content = ChatClient.create(chatModel)
                .prompt("今天是哪儿一天？")
                .tools(new DateTimeTools())
                .call()
                .content();
        System.out.println(content);
    }


    // 工具调用，声明式
    public static class DateTimeTools {
        @Tool(description = "获取用户所在时区的当前日期和时间")
        public String getCurrentDateTime() {
            return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
        }

        // description：工具的描述，这个非常必要填写，模型不会根据描述来决定是否调用该工具
        // returnDirect：工具的结果直接返回还是返回给模型
        @Tool(description = "在给定时间设置用户提醒，以 ISO-8601 格式提供", returnDirect = true)
        void setAlarm(
                @ToolParam(description = "采用 ISO-8601 格式的时间", required = true)  // 工具的参数，默认参数是必须的
                @Schema
                String time) {
            LocalDateTime alarmTime = LocalDateTime.parse(time, DateTimeFormatter.ISO_DATE_TIME);
            System.out.println("已设置提醒时间 " + alarmTime);
        }
    }


}
