package com.ai.springai.repository;

import lombok.AllArgsConstructor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Author leezihong
 * @Date 2026/9/29 14:44
 * @Version 1.0
 * @description 内存中保存
 */
@Component
@AllArgsConstructor
public class InMemoryChatHisRepository implements ChatHistoryRepository{


    private final Map<String,List<String>> chatHis = new HashMap<>();


    /**
     * 保存会话消息
     * @param type
     * @param chatId
     */
    @Override
    public void save(String type, String chatId) {
//        if (!chatHis.containsKey(type)){
//            chatHis.put(type,new ArrayList<>());
//        }
//        List<String> chatIdList = chatHis.get(type);
//        if (!chatIdList.contains(chatId)){
//            chatIdList.add(chatId);
//        }
        List<String> ids = chatHis.computeIfAbsent(type, k -> new ArrayList<>());
        if (!ids.contains(chatId)) {
            ids.add(chatId);
        }

    }

    /**
     * 获取所有当前类型的chatId
     * @param type
     * @return
     */
    @Override
    public List<String> getChatIds(String type) {
        //List<String> ids = chatHis.get(type);

        return chatHis.getOrDefault(type, new ArrayList<>());
    }
}
