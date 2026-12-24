package com.ai.springai.conf;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.mcp.McpConnectionInfo;
import org.springframework.ai.mcp.McpToolFilter;
import org.springframework.context.annotation.Configuration;

/**
 * @Author leezihong
 * @Date 2026/10/5 23:17
 * @Version 1.0
 * @description 工具过滤器
 */
@Configuration
public class CustomMcpToolFilter implements McpToolFilter {

    @Override
    public boolean test(McpConnectionInfo mcpConnectionInfo, McpSchema.Tool tool) {
//        if (tool.name().contains("Time")) {
//            return false;
//        }
        return true;
    }
}
