package com.ai.springai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;

/**
 * @Author leezihong
 * @Date 2026/9/29 18:02
 * @Version 1.0
 * @description 备忘录
 */
@Data
@TableName("NOTE")
public class Note implements Serializable {

    @TableField("ID")
    private Integer id;
    @TableField("DATE")
    private String date;
    @TableField("CONTENT")
    private String content;
}
