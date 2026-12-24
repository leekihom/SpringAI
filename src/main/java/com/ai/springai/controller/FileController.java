package com.ai.springai.controller;

import cn.hutool.core.util.StrUtil;
import com.ai.springai.entity.Result;
import com.ai.springai.tool.FileUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @Author leezihong
 * @Date 2026/10/1 22:35
 * @Version 1.0
 * @description TODO
 */
@RestController
@RequestMapping("/ai/file")
@AllArgsConstructor
@Slf4j
public class FileController {

    private final FileUtil fileUtil;

    /**
     * 文件上传
     */
    @PostMapping("/upload/{chatId}")
    public Result uploadFile(@PathVariable String chatId, @RequestParam MultipartFile file) {
        try {
            //校验文件类型
            String type = file.getContentType();
            if (StrUtil.equals(type, "application/pdf")){
                boolean saved = fileUtil.saveFile(file,chatId);
                return saved ? Result.ok() : Result.fail("文件上传失败");

            }
            else {
                return Result.fail("文件类型不支持, 请上传txt或pdf文件");
            }

        } catch (Exception e) {
            log.error("文件上传失败", e);
            return Result.fail("文件上传失败");
        }

    }


}
