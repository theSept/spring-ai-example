package org.liux.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 工具调用-- 工具的规格 -- 直接返回
 *
 * @date: 2025-10-14
 * @author: liuxu
 */
// @Component
public class Test07RunnerToolCall_ReturnDirect implements ApplicationRunner {


    private final DeepSeekChatModel chatModel;

    public Test07RunnerToolCall_ReturnDirect(DeepSeekChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        testChatClientToolContext();

    }

    private void testChatClientToolContext() {
        ToolCallback[] toolCallbacks = ToolCallbacks.from(new CustomerTools());

        // 编程的方式设置工具的响应直接返回给用户。
        // MethodToolCallback methodToolCallback = MethodToolCallback.builder()
        //         .toolObject(new CustomerTools())
        //         .toolMetadata(ToolMetadata.builder().returnDirect(true).build())
        //         .build();

        String content = ChatClient.create(chatModel)
                .prompt("获取ID是100的客户信息") //  用户提问信息，会传递给模型
                .toolCallbacks(toolCallbacks) // 添加工具
                .toolContext(Map.of("tenantId", "6666")) // 指定工具的上下文信息，会在工具的调用传递。不会传递给模型
                .call()
                .content();

        System.out.println(content);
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

}
