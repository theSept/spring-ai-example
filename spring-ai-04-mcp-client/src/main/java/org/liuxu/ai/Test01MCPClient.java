package org.liuxu.ai;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @date: 2025-10-24
 * @author: liuxu
 */
@Component
public class Test01MCPClient implements ApplicationRunner {

    @Autowired
    private DeepSeekChatModel chatModel;


    // 同步类型的MCP回到工具的提供者（服务端）
    @Autowired
    private SyncMcpToolCallbackProvider toolCallbackProvider;


    @Autowired
    private List<McpSyncClient> mcpSyncClients;  // For sync client


    @Override
    public void run(ApplicationArguments args) throws Exception {

        testChatClientMCP();

    }

    private void testChatClientMCP() {
        // 当启用工具回调（默认行为）时，所有 MCP 客户端注册的 MCP 工具都将作为ToolCallbackProvider实例提供
        ToolCallback[] toolCallbacks = toolCallbackProvider.getToolCallbacks();

        ChatClient chatClient = ChatClient.builder(chatModel)
                // .defaultSystem("你是一个智能助手，可用看天气。")
                .defaultToolCallbacks(toolCallbacks)
                .build();

        String content = chatClient.prompt("帮我看下北京的天气")
                .call().content();
        System.out.println("====》" + content);
    }
}
