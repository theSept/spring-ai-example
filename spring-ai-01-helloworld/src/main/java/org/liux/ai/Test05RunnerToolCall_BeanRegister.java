package org.liux.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.model.tool.ToolCallingChatOptions;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

/**
 * 工具调用-- 函数作为规范 -- 动态规范：@Bean的方式
 *
 * @date: 2025-10-14
 * @author: liuxu
 */
// @Configuration(proxyBeanMethods = false)
public class Test05RunnerToolCall_BeanRegister {

    public static final String CURRENT_WEATHER_TOOL = "currentWeather";

    WeatherService weatherService = new WeatherService();


    // 以bean的方式注册工具 ，beanName 作为工具的名称
    @Bean(CURRENT_WEATHER_TOOL)
    @Description("获取指定地点的天气情况")
    // 工具的描述
    Function<WeatherRequest, WeatherResponse> currentWeather() {
        return weatherService;
    }


    // @Component
    public static class Test05RunnerTool implements CommandLineRunner {

        private final DeepSeekChatModel chatModel;

        public Test05RunnerTool(DeepSeekChatModel chatModel) {
            this.chatModel = chatModel;
        }


        @Override
        public void run(String... args) throws Exception {

            // 添加工具ChatClient
            // testAddChatClient();

            // 添加默认工具ChatClient
            // testAddChatClientDefault();


            // 添加工具ChatModel
            // testAddChatModelChatOptions();

        }

        //  // 添加工具ChatModel
        private void testAddChatModelChatOptions() {
            ToolCallingChatOptions chatOptions = ToolCallingChatOptions.builder()
                    .toolNames(CURRENT_WEATHER_TOOL)
                    .build();
            Prompt prompt = new Prompt("北京的天气如何？摄氏度", chatOptions);

            String text = chatModel.call(prompt).getResult().getOutput().getText();
            System.out.println(text);
        }

        // 添加默认工具ChatClient
        private void testAddChatClientDefault() {
            ChatClient chatClient = ChatClient.builder(chatModel)
                    .defaultToolNames(CURRENT_WEATHER_TOOL)
                    .build();

            String content = chatClient
                    .prompt("北京的天气怎么样？摄氏度")
                    .call().content();
            System.out.println(content);
        }


        // 添加工具ChatClient
        private void testAddChatClient() {
            String content = ChatClient.create(chatModel)
                    .prompt("北京的天气怎么样？摄氏度")
                    .toolNames(CURRENT_WEATHER_TOOL) // 指定工具的名称
                    .call()
                    .content();

            System.out.println(content);
        }
    }


    public static class WeatherService implements Function<WeatherRequest, WeatherResponse> {
        public WeatherResponse apply(WeatherRequest request) {
            return new WeatherResponse(55.3, Unit.C);
        }
    }

    public enum Unit {C, F}

    // @ToolParam 指定入参 ，添加入参的描述
    public record WeatherRequest(@ToolParam(description = "一个城市或一个国家的名称") String location, Unit unit) {
    }

    public record WeatherResponse(double temp, Unit unit) {
    }
}
