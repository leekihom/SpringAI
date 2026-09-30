package com.ai.springai.mapper;


import com.ai.springai.entity.UserChatId;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * (UserChatId)表数据库访问层
 *
 * @author leezihong
 * @since 2026-09-29 16:21:56
 */
@Mapper
public interface UserChatIdMapper extends BaseMapper<UserChatId> {

    int save(UserChatId userChatId);
}

