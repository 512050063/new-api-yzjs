package com.newapi.yzjs.controller;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSONObject;

import com.newapi.yzjs.annotation.Log;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.common.SymbolConstant;
import com.newapi.yzjs.util.MinioUtil;
import com.newapi.yzjs.util.RedisUtil;
import io.minio.ObjectWriteResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.newapi.exception.BusinessException;
import java.io.InputStream;
import java.util.Objects;

/**
 * @author LuHengGuang
 * @description Minio
 * @since 2025-03-19 下午3:11
 **/
@Slf4j
@RestController
@RequestMapping("/minio")
@Tag(name = "Minio接口", description = "Minio接口")
public class MinioController {

    @Resource
    private MinioUtil minioUtils;

    @Value("${minio.bucket}")
    private String bucketName;

    /**
     * 文件上传
     *
     * @param file 文件 必传
     * @return 图片名称
     */

    @Operation(summary = "文件上传")
    @PostMapping(value = "/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        if (StrUtil.isBlank(bucketName)) {
            throw new BusinessException("获取存储桶名失败");
        }
        // 校验桶是否存在
        Boolean flag = minioUtils.bucketExists(bucketName);
        if (!flag) {
            minioUtils.createBucket(bucketName);
        }
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            // 获取上传时文件名
            String filename = file.getOriginalFilename();
            // 新文件名称 uuid + 原后缀(文件类型)
            String newFileName = IdUtil.simpleUUID() + Objects.requireNonNull(filename).substring(filename.lastIndexOf(SymbolConstant.DOT));
            ObjectWriteResponse objectWriteResponse = minioUtils.uploadFile(bucketName, file, newFileName, file.getContentType());
            return Result.ok(bucketName + "/" + objectWriteResponse.object());
        } catch (Exception e) {
            throw new BusinessException("上传失败" + e.getMessage());
        } finally {
            IoUtil.close(inputStream);
        }
    }

    /**
     * 文件下载
     *
     * @param fileName 文件名称
     */

    @Operation(summary = "文件下载")
    @GetMapping("/download")
    public void download(@RequestParam("fileName") String fileName, HttpServletResponse response) {
        InputStream fileInputStream = null;
        try {
            if (StrUtil.isBlank(bucketName)) {
                throw new BusinessException("获取存储桶名失败");
            }
            fileInputStream = minioUtils.getObject(bucketName, fileName);
            response.setCharacterEncoding("UTF-8");
            response.setContentType("application/force-download");
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName);
            IoUtil.copy(fileInputStream, response.getOutputStream());
        } catch (Exception e) {
            throw new BusinessException("下载失败" + e.getMessage());
        } finally {
            IoUtil.close(fileInputStream);
        }
    }

    /**
     * 大文件上传
     *
     * @param file       文件
     * @param partNumber 当前分片序号
     * @param totalParts 总分片数
     * @param fileId     分片前文件唯一标识
     * @param extension  文件后缀
     * @return 视频名称
     */
    @Operation(summary = "大文件上传")
    @PostMapping(value = "/upload/large")
    @SneakyThrows(Exception.class)
    public Result<JSONObject> uploadFile(@Parameter(description = "文件", required = true) @RequestParam("file") MultipartFile file,
                                         @Parameter(description = "当前分片序号", required = true) @RequestParam("partNumber") int partNumber,
                                         @Parameter(description = "总分片数", required = true) @RequestParam("totalParts") int totalParts,
                                         @Parameter(description = "分片前文件唯一标识", required = true) @RequestParam("fileId") String fileId,
                                         @Parameter(description = "文件后缀", required = true) @RequestParam("extension") String extension
    ) {
        // 校验桶是否存在
        Boolean flag = minioUtils.bucketExists(bucketName);
        if (!flag) {
            minioUtils.createBucket(bucketName);
        }
        // 生成分片对象名称
        String partObjectName = fileId + "_part_" + partNumber + extension;
        JSONObject data = new JSONObject();
        // 判断分片前的这个文件之前是否已经上传
        if (RedisUtil.getCacheObject("file:" + bucketName + "/" + fileId + extension) != null) {
            data.put("fileName", bucketName + "/" + fileId + extension);
            data.put("partNumber", totalParts);
            data.put("totalParts", totalParts);
            return Result.ok(data);
        }
        // 从redis获取,是否已经上传(实现断点续传)
        if (RedisUtil.getCacheObject("file:" + partObjectName) != null) {
            log.info("{}已上传,跳过上传", partObjectName);
            return Result.ok();
        }
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            minioUtils.putObject(bucketName, partObjectName, inputStream);
            // 使用 Redis 记录每个分片的上传状态(实现断点续传)
            RedisUtil.setCacheObject("file:" + partObjectName, "uploaded");
            // 检查所有分片是否都已上传
            // 统计已上传的分片数量
            int uploadedChunks = 0;
            for (int i = 1; i <= totalParts; i++) {
                String currentPartObjectName = fileId + "_part_" + i + extension;
                if (RedisUtil.getCacheObject("file:" + currentPartObjectName) != null) {
                    uploadedChunks++;
                }
            }
            // 如果所有分片都上传完毕，进行合并操作
            if (uploadedChunks == totalParts) {
                ObjectWriteResponse objectWriteResponse = minioUtils.mergeParts(bucketName, fileId, extension, totalParts);
                log.info("文件 {} 上传完成并已合并！", fileId);
                RedisUtil.setCacheObject("file:" + bucketName + "/" + objectWriteResponse.object(), "uploaded");
                // 删除所有分片对象的记录
                for (int i = 1; i <= totalParts; i++) {
                    String currentPartObjectName = fileId + "_part_" + i + extension;
                    RedisUtil.deleteObject("file:" + currentPartObjectName);
                }
                data.put("fileName", bucketName + "/" + objectWriteResponse.object());
            } else {
                log.info("{} 上传成功", partObjectName);
            }
            data.put("partNumber", uploadedChunks);
            data.put("totalParts", totalParts);
            return Result.ok(data);
        } catch (Exception e) {
            log.error("上传失败: {}", e.getMessage());
            throw new BusinessException("上传失败");
        } finally {
            IoUtil.close(inputStream);
        }
    }

}