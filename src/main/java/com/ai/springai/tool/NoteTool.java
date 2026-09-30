package com.ai.springai.tool;

import com.ai.springai.entity.Note;
import com.ai.springai.mapper.NoteMapper;
import lombok.AllArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;

/**
 * @Author leezihong
 * @Date 2026/9/29 18:05
 * @Version 1.0
 * @description 备忘录工具
 */
@Component
@AllArgsConstructor
public class NoteTool {

    private final NoteMapper noteMapper;

    @Tool(description = "保存备忘录")
    public void saveNote(@ToolParam(description = "备忘录内容") String content,
                         @ToolParam(description = "日期") String date) {
        Note note = new Note();
        note.setContent(content);
        note.setDate(date);
        noteMapper.save(note);
    }

    @Tool(description = "获取备忘录")
    public List<Note> getNote(@ToolParam(description = "日期") String date) {
        // TODO: 获取备忘录
        return noteMapper.findAllNotesByTimestamp(date);
    }
}
