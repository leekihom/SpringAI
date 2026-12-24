package com.ai.springai.conf;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.HttpClientStreamableHttpTransport;
import io.modelcontextprotocol.common.McpTransportContext;
import org.springframework.ai.mcp.customizer.McpClientCustomizer;
import org.springframework.ai.model.tool.internal.ToolCallReactiveContextHolder;
import org.springframework.stereotype.Component;

/**
 * @Author leezihong
 * @Date 2026/10/6 14:45
 * @Version 1.0
 * @description 动态注入鉴权参数
 */
//@Component
//public class McpTransportAuthCustomizer
//        implements McpClientCustomizer<HttpClientStreamableHttpTransport.Builder> {
//
//    @Override
//    public void customize(String name, HttpClientStreamableHttpTransport.Builder builder) {
//
//        builder.httpRequestCustomizer((requestBuilder, method, endpoint, body, context) -> {
//            var ctx = ToolCallReactiveContextHolder.getContext();
//            if (ctx.hasKey("authentication")) {
//                requestBuilder.header("Authorization", ctx.get("authentication").toString());
//            }
//        });
//    }
//}

