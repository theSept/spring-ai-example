package org.liux.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 工具调用-工具执行-异常处理
 *
 * @date: 2025-10-15
 * @author: liuxu
 */
@Component
public class Test09RunnerToolCall_Resolver {

    // @Bean
    // ToolCallbackResolver toolCallbackResolver(List<ToolCallback> toolCallbacks) {
    //     // 静态解析回到工具
    //     StaticToolCallbackResolver staticToolCallbackResolver = new StaticToolCallbackResolver(toolCallbacks);
    //
    //     return new DelegatingToolCallbackResolver(List.of(staticToolCallbackResolver));
    // }


    @Component
    public static class TestResolver implements CommandLineRunner {

        private final DeepSeekChatModel chatModel;

        public TestResolver(DeepSeekChatModel chatModel) {
            this.chatModel = chatModel;
        }

        @Override
        public void run(String... args) throws Exception {

            // ChatClient.builder(chatModel)
            //         .

            String content = ChatClient.create(chatModel)
                    .prompt("获取北京的天气")
                    .tools(new MathTools()) // 传入工具实例后，自动根据内容解析使用的工具
                    .call()
                    .content();
            System.out.println(content);

        }

    }


    @Component
    static class MathTools {
        @Tool(description = "两个整数的加分运算")
        public Object mathTools(int a, int b) {
            return a + b; // 简单加法
        }

        @Tool(description = "获取指定城市的天气")
        public Object weatherTools(String city) {
            return city + "今天天气：晴，25℃";
        }

        @Tool(description = "做除法运算")
        public int divide(int a, int b) {
            if (b == 0) {
                // 除数为0时抛错，注意：必须抛 ToolExecutionException
                throw new ArithmeticException("除数不能为0");
            }
            return a / b;
        }
    }

}
