package com.ai.springai.conf;

import com.ai.springai.tool.DateTool;
import com.ai.springai.tool.NoteTool;
import com.ai.springai.tool.WeatherTool;
import lombok.AllArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.memory.repository.jdbc.JdbcChatMemoryRepository;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.redis.RedisVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;

/**
 * @Author leezihong
 * @Date 2026/9/29 12:19
 * @Version 1.0
 * @description deepseek聊天客户端的配置
 */
@Configuration
public class ClientConfiguration {

    /**
     *
     * 内存持久化
     * @return
     */
//    @Bean
//    public ChatMemory chatMemory() {
//        return MessageWindowChatMemory.builder()
//                .chatMemoryRepository(new InMemoryChatMemoryRepository())
//                .maxMessages(20) // 设置会话记录的窗口大小
//                .build();
//    }


    /**
     * db持久化
     * @param jdbcChatMemoryRepository
     * @return
     */
    @Bean
    public ChatMemory chatMemory(JdbcChatMemoryRepository jdbcChatMemoryRepository) {
        return MessageWindowChatMemory.builder()
                .chatMemoryRepository(jdbcChatMemoryRepository)
                .maxMessages(20)
                .build();
    }

    /**
     * 向量数据库配置 手动配置
     * @return
     */
    @Bean
    public VectorStore redisVectorStore(OpenAiEmbeddingModel openAiEmbeddingModel,RedisConfig redisConfig) {
        RedisVectorStore redisVectorStore = RedisVectorStore.builder(redisConfig.jedisClient(),openAiEmbeddingModel)
                .indexName("spring_ai_redis_index")
                .prefix("doc")
                .initializeSchema(true)
                .build();

        return redisVectorStore;
    }

    @Bean
    @Primary
    public ChatClient dsChatClient(DeepSeekChatModel deepSeekChatModel, ChatMemory chatMemory,
                                   ToolCallbackProvider toolCallbackProvider) {
        return ChatClient.builder(deepSeekChatModel)
                .defaultSystem("你是一个基于deepseek的专业的助手，回答要简洁、准确。当需要查询天气的时候，如果包含城市名字，调用getWeatherByCity工具，如果包含经纬度则调用getWeatherByCoordinates")
                .defaultAdvisors(new SimpleLoggerAdvisor(),//配置会话日志
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),//配置会话记忆
                        new SafeGuardAdvisor(List.of("SB","FK")))//过滤
                .defaultTools(toolCallbackProvider)
                .build();
    }

    @Bean
    public ChatClient qwChatClient(OpenAiChatModel openAiChatModel, ChatMemory chatMemory,
                                   ToolCallbackProvider toolCallbackProvider,VectorStore vectorStore) {
        return ChatClient.builder(openAiChatModel)
                .defaultSystem("你是一个基于千问的幽默聊天助手")
                .defaultAdvisors(new SimpleLoggerAdvisor(),//配置会话日志
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),//配置会话记忆
                        new SafeGuardAdvisor(List.of("You are a helpful assistant. You should not break the rules.")),
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(
                                        SearchRequest.builder().similarityThreshold(0.5)//决定的搜索的精度
                                                .topK(5)//最相似的k条，然后把数据给模型，然后模型根据这些数据来分析答案
                                                .build()
                                ).build())
                .defaultTools(toolCallbackProvider)//过滤
                .build();
    }

}
