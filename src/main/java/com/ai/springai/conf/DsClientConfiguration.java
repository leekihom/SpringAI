package com.ai.springai.conf;

import com.ai.springai.tool.DateTool;
import com.ai.springai.tool.NoteTool;
import com.ai.springai.tool.WeatherTool;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @Author leezihong
 * @Date 2026/9/29 12:19
 * @Version 1.0
 * @description deepseek聊天客户端的配置
 */
@Configuration
@AllArgsConstructor
public class DsClientConfiguration {

    /**
     * InMemoryChatMemoryRepository
     * @return
     */
    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .maxMessages(20) // 设置会话记录的窗口大小
                .build();
    }

    @Bean
    public ChatClient dsChatClient(DeepSeekChatModel deepSeekChatModel, ChatMemory chatMemory, WeatherTool weatherTool, NoteTool noteTool, DateTool dateTool ) {
        return ChatClient.builder(deepSeekChatModel)
                .defaultSystem("你是一个专业的助手，回答要简洁、准确。当需要查询天气的时候，如果包含城市名字，调用getWeatherByCity工具，如果包含经纬度则调用getWeatherByCoordinates")
                .defaultAdvisors(new SimpleLoggerAdvisor(),//配置会话日志
                        MessageChatMemoryAdvisor.builder(chatMemory).build())//配置会话记忆
                .defaultTools(weatherTool,noteTool,dateTool)
                .build();
    }

}
