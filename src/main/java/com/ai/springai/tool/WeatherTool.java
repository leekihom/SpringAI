package com.ai.springai.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * @Author leezihong
 * @Date 2026/9/29 17:34
 * @Version 1.0
 * @description 天气工具
 */
@Component
public class WeatherTool {

    @Tool(name = "getWeatherByCity", description = "根据城市查询天气")
    public String getWeatherByCity(@ToolParam(description = "城市名称") String city) {
        return "今天多云";
    }
    @Tool(name = "getWeatherByCoordinates", description = "根据经纬度查询天气")
    public String getWeatherByCoordinates(@ToolParam(description = "经纬度") String location) {
        return "今天暴雨";
    }
}
