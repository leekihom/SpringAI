package com.ai.springai.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author leezihong
 * @Date 2026/10/1 22:41
 * @Version 1.0
 * @description TODO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result {
    private Integer ok;
    private String msg;

    public static Result ok() {
        return new Result(1, "ok");
    }

    public static Result fail(String msg) {
        return new Result(0, msg);
    }
}
