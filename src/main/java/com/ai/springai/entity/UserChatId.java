package com.ai.springai.entity;

import java.io.Serializable;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * (UserChatId)实体类
 *
 * @author leezihong
 * @since 2026-09-29 16:21:57
 */
@Data
@TableName("USER_CHAT_ID")
public class UserChatId implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableField("TYPE")
    private String type;
    

    @TableField("CHAT_ID")
    private String chatId;
    
}
