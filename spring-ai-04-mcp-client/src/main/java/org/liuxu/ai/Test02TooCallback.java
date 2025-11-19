package org.liuxu.ai;

import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

/**
 * @date: 2025-10-26
 * @author: liuxu
 */
// @Component
public class Test02TooCallback implements ApplicationRunner {

    @Autowired
    DeepSeekChatModel chatModel;

    @Autowired
    List<McpSyncClient> syncClients;

    @Override
    public void run(ApplicationArguments args) throws Exception {

        SyncMcpToolCallbackProvider syncMcpToolCallbackProvider = new SyncMcpToolCallbackProvider(syncClients);
        ToolCallback[] toolCallbacks1 = syncMcpToolCallbackProvider.getToolCallbacks();

        List<ToolCallback> toolCallbacks = McpToolUtils.getToolCallbacksFromSyncClients(syncClients);

        ChatClient chatClient = ChatClient.builder(chatModel)
                .defaultToolCallbacks(toolCallbacks1)
                .build();

        String content = chatClient.prompt("查询下上海今天的天气").call().content();
        System.out.println("====》" + content);

    }


    // 用于动态选择客户端子集
    public ToolCallbackProvider buildProvider(Set<String> allowedServerNames) {
        // Filter by server.name().
        List<McpSyncClient> selected = syncClients.stream()
                .filter(c -> allowedServerNames.contains(c.getServerInfo().name()))
                .toList();

        return new SyncMcpToolCallbackProvider(selected);
    }

}
