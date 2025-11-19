package org.liux.ai;

import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.deepseek.DeepSeekChatOptions;
import org.springframework.ai.deepseek.api.DeepSeekApi;
import org.springframework.beans.BeansException;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 编程式操作 Deep seek
 */
// @Component
public class Test01Runner_HelloProgramming implements CommandLineRunner, ApplicationContextAware {


    private ConfigurableApplicationContext applicationContext;


    @Override
    public void run(String... args) throws Exception {

        String deepseekKey = applicationContext.getEnvironment().getProperty("spring.ai.deepseek.api-key");
        System.out.println("deepseekKey==》" + deepseekKey);
        DeepSeekApi deepSeekApi = DeepSeekApi.builder()
                .apiKey(deepseekKey)
                .build();
        DeepSeekChatOptions options = DeepSeekChatOptions.builder()
                .model(DeepSeekApi.ChatModel.DEEPSEEK_CHAT.getValue())
                .temperature(0.8)
                .maxTokens(200)
                .build();
        DeepSeekChatModel chatModel = DeepSeekChatModel.builder()
                .deepSeekApi(deepSeekApi)
                .defaultOptions(options)
                .build();
        ChatResponse response = chatModel.call(
                new Prompt("请说出神雕侠侣中四位称得上大侠的人物，字数限制150字"));

        ChatResponseMetadata metadata = response.getMetadata();
        System.out.println("result=>" + response.getResult());
        System.out.println("getPromptMetadata==>" + metadata.getPromptMetadata());

    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        if (applicationContext instanceof ConfigurableApplicationContext context) {
            this.applicationContext = context;
        }
    }
}