package com.ai.springai.repository;

import java.util.List;

/**
 * @Author leezihong
 * @Date 2026/9/29 14:45
 * @Version 1.0
 * @description TODO
 */
public interface ChatHistoryRepository {

    void save(String type,String chatId);

    List<String> getChatIds(String type);
}
