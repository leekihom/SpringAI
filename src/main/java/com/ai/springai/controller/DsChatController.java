package com.ai.springai.controller;

import cn.hutool.core.util.StrUtil;
import com.ai.springai.entity.UserChatId;
import com.ai.springai.mapper.UserChatIdMapper;
import com.ai.springai.repository.ChatHistoryRepository;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * @Author leezihong
 * @Date 2026/9/29 12:42
 * @Version 1.0
 * @description deepseek对话
 */
@RestController
@RequestMapping("/ai/ds/")
@Slf4j
public class DsChatController {

    private final ChatClient dsChatClient;
    private final ChatMemory chatMemory;
    private final ChatHistoryRepository chatHistoryRepository;

    private final UserChatIdMapper userChatIdMapper;


    private static final String type = "CHAT";

    public DsChatController(@Qualifier("dsChatClient") ChatClient dsChatClient, ChatMemory chatMemory, ChatHistoryRepository chatHistoryRepository, UserChatIdMapper userChatIdMapper) {
        this.dsChatClient = dsChatClient;
        this.chatMemory = chatMemory;
        this.chatHistoryRepository = chatHistoryRepository;
        this.userChatIdMapper = userChatIdMapper;
    }


    @GetMapping("/generate")
    public String generate(@RequestParam String question,
                           @RequestParam(required = false) String chatId) {
        log.info("generate -> chatId:{}, question:{}", chatId, question);
        String res = dsChatClient.prompt()
                        .user(question)//用户提示词
                        .call()
                        .content();

        log.info("generate <- chatId:{}, res:{}", chatId, res);
        return res;
    }

    @GetMapping(value = "/generateStream")
    public Flux<String> generateStream(@RequestParam String question,
                                       @RequestParam(required = false) String chatId,
                                       HttpServletResponse response) {
        log.info("generateStream -> chatId:{}, question:{}", chatId, question);
        response.setCharacterEncoding("UTF-8");


        String key = StrUtil.isBlank(chatId) ? "default" : chatId;

        //保存会话
        //chatHistoryRepository.save(type, key);
        UserChatId userChatId = new UserChatId();
        userChatId.setType(type);
        userChatId.setChatId(key);
        userChatIdMapper.save(userChatId);
        Flux<String> res = dsChatClient.prompt()
                .user(question)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, key))//传递会话id
                .stream()
                .content();
                //.contextWrite(ctx -> ctx.put("authentication","Bearer token-123"));

        return res;
    }

    /**
     * 前端删除会话时调用，释放后端保存的上下文。
     */
    @GetMapping("/chat/{chatId}")
    public Map<String, Object> clearChat(@PathVariable String chatId) {
        //List<Message> messages = chatMemory.get(chatId);
        //log.info("clearChat -> chatId:{}, messages:{}", chatId, messages);
        //清除会话历史
        chatMemory.clear(chatId);
        //清除chatid的数据
        UpdateWrapper<UserChatId> queryWrapper = new UpdateWrapper<>();
        queryWrapper.lambda().eq(UserChatId::getChatId, chatId);
        userChatIdMapper.delete(queryWrapper);
        log.info("clearChat -> chatId:{}, removed:{}", chatId, true);
        return Map.of("chatId", chatId, "cleared", true);
    }
}
