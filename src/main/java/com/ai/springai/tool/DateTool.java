package com.ai.springai.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * @Author leezihong
 * @Date 2026/9/29 18:13
 * @Version 1.0
 * @description 日期工具
 */
@Component
public class DateTool {

    /**
     * 获取当前日期
     * @return 当前日期，格式为yyyy-MM-dd
     */
    @Tool(description = "获取当前日期")
    public String getCurrentDate() {
        return LocalDateTime.now().toString();
    }
}
