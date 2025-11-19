package org.liuxu.ai;

import org.liuxu.ai.zhipu.ZhiPuAIChatModel;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.zhipuai.ZhiPuAiChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 文本模型
 *
 * @date: 2025-10-16
 * @author: liuxu
 */
// @Component
public class Test01_HelloZHIPUAI implements CommandLineRunner {

    // private final ZhiPuAiImageModel imageModel;

    private final ZhiPuAiChatModel chatModel;

    public Test01_HelloZHIPUAI(ZhiPuAiChatModel chatModel) {

        this.chatModel = chatModel;
    }

    @Override
    public void run(String... args) throws Exception {

        // 运行时 构建chat的选项
        ZhiPuAiChatOptions chatOptions = ZhiPuAiChatOptions.builder()
                .model(ZhiPuAIChatModel.GLM_4_5_AIR.value) // 选择使用的大模型
                .temperature(0.5)
                .build();

        // 提示词：用户提问 + chat选项
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("提问你的所有内容回答不要超过150个字符，并且思考不要太多，我限制了最大的max_tokens是500，你的思考也会占用，你需要自己权衡思考和回答的字符tokens数量"),
                new UserMessage("列举出喜欢杨过的5位女性")),
                chatOptions);

        ChatResponse response = chatModel.call(prompt);
        // response.getResult().getOutput().getMedia()

        String text = response.getResult().getOutput().getText();


        System.out.println(text);

    }


}
