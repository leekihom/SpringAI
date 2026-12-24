package com.ai.springai.tool;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;

/**
 * @Author leezihong
 * @Date 2026/10/1 22:36
 * @Version 1.0
 * @description TODO
 */
@Component
@AllArgsConstructor
@Slf4j
public class FileUtil {

    private final VectorStore vectorStore;
    private final static String FILE_PATH = "files";

    /**
     * 把文件保存到file文件夹中，然后根据类型，执行不同的保存操作
     * @param file
     * @param chatId
     * @return
     */
    public boolean saveFile(MultipartFile file, String chatId){
        log.info("saveFile: {}", file.getOriginalFilename());

        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            log.error("文件名称为空");
            return false;
        }
        // 只取文件名部分，防止路径穿越
        filename = new File(filename).getName();

        try {
            // 确保 files 目录存在
            File dir = new File(FILE_PATH);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 目标文件在 files 目录下
            File target = new File(dir, filename);

            // 文件已存在，直接返回，不重复写入
            if (target.exists()) {
                log.info("文件已存在，跳过写入: {}", filename);
                return true;
            }

            // 写入文件
            Files.copy(file.getInputStream(), target.toPath());
            if (file.getContentType().equals("application/pdf")){
                writePdfToVectorStore(file, chatId);
            } else if (file.getContentType().equals("text/plain")) {
                writeTxtToVectorStore(file, chatId);
            }
            return true;
        } catch (IOException e) {
            log.error("Failed to save File resource.", e);
            return false;
        }
    }

    public boolean savePdf(MultipartFile file, String chatId){
        boolean saveFile = this.saveFile(file, chatId);
        //写入向量库
        writePdfToVectorStore(file,chatId);
        return saveFile;
    }

    public boolean saveTxt(MultipartFile file, String chatId){
        boolean saveFile = this.saveFile(file, chatId);
        writeTxtToVectorStore(file,chatId);
        return saveFile;
    }


    public void writePdfToVectorStore(MultipartFile file, String chatId) {
        PagePdfDocumentReader reader = new PagePdfDocumentReader(
                file.getResource(), // 文件源
                PdfDocumentReaderConfig.builder()
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                        .withPagesPerDocument(1) // 每1页PDF作为一个Document
                        .build()
        );
        // 读取PDF文档，拆分为Document
        List<Document> documents = reader.get();
        documents.forEach(document -> {
            document.getMetadata().put("chat_id", chatId);
            document.getMetadata().put("file_name", Objects.requireNonNull(file.getOriginalFilename()));
        });
        // 写入向量库
        vectorStore.add(documents);
    }

    public void writeTxtToVectorStore(MultipartFile file, String chatId) {
        TextReader textReader = new TextReader(file.getResource());
        List<Document> documents = textReader.get();

        // 切片
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(500)            // 每个 chunk 的目标 token 数
                .withMinChunkSizeChars(100)    // chunk 最小字符数
                .withMinChunkLengthToEmbed(5)  // 小于该长度的 chunk 不参与嵌入
                .withMaxNumChunks(10000)       // 最大 chunk 数
                .build();
        List<Document> splitDocuments = splitter.apply(documents);

        // 切片后注入元数据
        splitDocuments.forEach(document -> {
            document.getMetadata().put("chat_id", chatId);
            document.getMetadata().put("file_name", Objects.requireNonNull(file.getOriginalFilename()));
        });
        // 存入向量库
        vectorStore.add(splitDocuments);
    }


}
