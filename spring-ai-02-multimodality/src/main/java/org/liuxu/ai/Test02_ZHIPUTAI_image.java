package org.liuxu.ai;

import org.liuxu.ai.zhipu.ZhiPuAIChatModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.ai.zhipuai.ZhiPuAiImageModel;
import org.springframework.ai.zhipuai.ZhiPuAiImageOptions;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 视觉理解模型
 *
 * @date: 2025-10-17
 * @author: liuxu
 */
// @Component
public class Test02_ZHIPUTAI_image implements CommandLineRunner {

    private final ZhiPuAiImageModel imageModel;

    public Test02_ZHIPUTAI_image(ZhiPuAiImageModel imageModel) {
        this.imageModel = imageModel;
    }

    @Override
    public void run(String... args) throws Exception {
        ZhiPuAiImageOptions imageOptions = ZhiPuAiImageOptions.builder()
                .model(ZhiPuAIChatModel.COGVIEW_4_250304.value)
                .build();
        ImagePrompt prompt = new ImagePrompt("一只有着浅奶油色皮毛的迷你金毛犬", imageOptions);
        ImageResponse call = imageModel.call(prompt);
        String url = call.getResult().getOutput().getUrl();
        System.out.println("url====》" + url);
    }
}
