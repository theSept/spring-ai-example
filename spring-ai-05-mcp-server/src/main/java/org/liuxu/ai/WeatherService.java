package org.liuxu.ai;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

/**
 * 注解实现天气的工具
 */
@Service
public class WeatherService {
    @Tool(description = "获取特定纬度经度的天气预报")
    public String getWeatherForecastByLocation(@ToolParam(description = "位置的纬度") double latitude, @ToolParam(description = "位置的经度") double longitude) {
        // Implementation using weather.gov API
        System.out.printf("%f,%f ===》获取特定纬度经度的天气预报。。。。。", latitude, longitude);
        return "高温 45° 微风8级";
    }

    @Tool(description = "获取指定城市的天气")
    public String getAlerts(@ToolParam(description = "城市名称") String state) {
        // Implementation using weather.gov API
        System.out.printf("%s ===》指定城市的天气。。。。。", state);
        return "高温 45° 微风8级";
    }
}