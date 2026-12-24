package com.ai.springai.controller;

import cn.hutool.core.util.StrUtil;
import com.ai.springai.entity.UserChatId;
import com.ai.springai.mapper.UserChatIdMapper;
import com.ai.springai.repository.ChatHistoryRepository;
import com.ai.springai.tool.FileUtil;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * @Author leezihong
 * @Date 2026/10/1 20:08
 * @Version 1.0
 * @description TODO
 */
@RestController
@RequestMapping("/ai/qw/")
@Slf4j
public class QwChatController {


    private final ChatClient qwChatClient;
    private final ChatMemory chatMemory;
    private final UserChatIdMapper userChatIdMapper;
    private final FileUtil fileUtil;
    private final VectorStore vectorStore;

    private static final String type = "CHAT";

    public QwChatController(@Qualifier("qwChatClient") ChatClient qwChatClient,
                            ChatMemory chatMemory,
                            UserChatIdMapper userChatIdMapper,
                            VectorStore vectorStore,
                            FileUtil fileUtil) {
        this.qwChatClient = qwChatClient;
        this.chatMemory = chatMemory;
        this.userChatIdMapper = userChatIdMapper;
        this.fileUtil = fileUtil;
        this.vectorStore = vectorStore;

    }


    @GetMapping("/generate")
    public String generate(@RequestParam String question,
                           @RequestParam(required = false) String chatId) {
        log.info("generate -> chatId:{}, question:{}", chatId, question);
        String res = qwChatClient.prompt()
                .user(question)//用户提示词
                .call()
                .content();

        log.info("generate <- chatId:{}, res:{}", chatId, res);
        return res;
    }

    @PostMapping(value = "/generateStream")
    public Flux<String> generateStream(@RequestParam String question,
                                       @RequestParam(required = false) String chatId,
                                       @RequestPart(value = "file", required = false) MultipartFile file,
                                       HttpServletResponse response) throws InterruptedException {
        log.info("generateStream -> chatId:{}, question:{}", chatId, question);
        response.setCharacterEncoding("UTF-8");

        String key = StrUtil.isBlank(chatId) ? "default" : chatId;
        //如果有文件的话，先解析文件
        if (file != null) {
            fileUtil.saveFile(file,chatId);
            log.info("文件写入向量库完成，chatId={}", chatId);
            Thread.sleep(500);
        }
        //保存会话
        UserChatId userChatId = new UserChatId();
        userChatId.setType(type);
        userChatId.setChatId(key);
        userChatIdMapper.save(userChatId);
        SearchRequest searchRequest = SearchRequest.builder().similarityThreshold(0.5).topK(5).build();
        List<Document> documents = vectorStore.similaritySearch(searchRequest);


        Flux<String> res = qwChatClient.prompt()
                .user(question)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, key))//传递会话id
                .stream()
                .content();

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
