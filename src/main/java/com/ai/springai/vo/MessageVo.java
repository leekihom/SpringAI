package com.ai.springai.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.ai.chat.messages.Message;

/**
 * @Author leezihong
 * @Date 2026/9/29 14:33
 * @Version 1.0
 * @description
 */
@Data
@NoArgsConstructor
public class MessageVo {

    private String role;

    private String content;

    /**
     * 构造函数
     * @param msg
     */
    public MessageVo(Message msg) {
        switch (msg.getMessageType()) {
            case USER:
                this.role = "user";
                break;
            case ASSISTANT:
                this.role = "assistant";
                break;
            default:
                this.role = "unknown";
                break;
        }
        this.content = msg.getText();
    }
}
