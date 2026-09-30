package com.ai.springai.mapper;


import com.ai.springai.entity.Note;
import com.ai.springai.entity.UserChatId;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.sql.Timestamp;
import java.util.List;

/**
 * (UserChatId)表数据库访问层
 *
 * @author leezihong
 * @since 2026-09-29 16:21:56
 */
@Mapper
public interface NoteMapper extends BaseMapper<Note> {

    int save(Note note);

    List<Note> findAllNotesByTimestamp(String date);
}

