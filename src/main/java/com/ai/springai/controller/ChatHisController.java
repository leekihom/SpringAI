package com.ai.springai.controller;

import com.ai.springai.entity.UserChatId;
import com.ai.springai.mapper.UserChatIdMapper;
import com.ai.springai.repository.ChatHistoryRepository;
import com.ai.springai.vo.MessageVo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.ChatMemoryRepository;
import org.springframework.ai.chat.messages.Message;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author leezihong
 * @Date 2026/9/29 14:31
 * @Version 1.0
 * @description 会话历史
 */
@RestController
@RequestMapping("/ai/his/")
@AllArgsConstructor
@Slf4j
public class ChatHisController {

    private final ChatHistoryRepository chatHistoryRepository;
    private final ChatMemory chatMemory;
    private final UserChatIdMapper mapper;

    /**
     * 根据会话类型获取所有的会话历史
     * @param type
     * @return
     */
    @GetMapping("/getAllChatIdsByType")
    public List<String> getHis(@RequestParam("type") String type) {
        LambdaQueryWrapper<UserChatId> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserChatId::getType, type);
        List<UserChatId> userChatIds = mapper.selectList(queryWrapper);
        if (userChatIds != null && !userChatIds.isEmpty()){
            return userChatIds.stream().map(UserChatId::getChatId).toList();
        }
        //return chatHistoryRepository.getChatIds(type);
        return new ArrayList<>();
    }

    @GetMapping("/getChatHis")
    public List<MessageVo> getChatHis(@RequestParam("type") String type, @RequestParam("chatId") String chatId) {
        List<Message> messages = chatMemory.get(chatId);

        return messages.stream().map(MessageVo::new).toList();
    }
}
