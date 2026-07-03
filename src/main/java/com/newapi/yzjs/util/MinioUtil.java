package com.newapi.yzjs.util;


import io.minio.*;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @author LuHengGuang
 * @since 2024-11-08 下午4:19
 * @description Minio 工具类
 **/
@Slf4j
@Component
@RequiredArgsConstructor
@SuppressWarnings("unused")
public class MinioUtil {

    private final MinioClient minioClient;

    /**
     * 文件上传
     *
     * @param bucketName  存储桶
     * @param file        文件名
     * @param fileName    文件名
     * @param contentType 文件类型
     * @return rsp
     */
    @SneakyThrows(Exception.class)
    public ObjectWriteResponse uploadFile(String bucketName, MultipartFile file, String fileName, String contentType) {
        InputStream inputStream = file.getInputStream();
        return minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .contentType(contentType)
                        .stream(inputStream, inputStream.available(), -1)
                        .build());
    }


    @SneakyThrows(Exception.class)
    public ObjectWriteResponse uploadFile(String bucketName, InputStream inputStream, String fileName, String contentType) {
        return minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(fileName)
                        .contentType(contentType)
                        .stream(inputStream, inputStream.available(), -1)
                        .build());
    }

    /**
     * 文件下载
     *
     * @param bucketName 存储桶
     * @param objectName 文件名
     * @return 二进制流
     */
    @SneakyThrows(Exception.class)
    public InputStream getObject(String bucketName, String objectName) {
        return minioClient.getObject(
                GetObjectArgs.builder()
                        .bucket(bucketName)
                        .object(objectName)
                        .build());
    }

    /**
     * 判断Bucket是否存在 true:存在
     *
     * @param bucketName bucketName
     * @return rsp
     */
    @SneakyThrows(Exception.class)
    public Boolean bucketExists(String bucketName) {
        return minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
    }

    /**
     * 创建桶
     *
     * @param bucketName 存储桶名称
     */
    @SneakyThrows(Exception.class)
    public void createBucket(String bucketName) {
        minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
    }

    /**
     * 数据上传
     */
    public void putObject(String bucketName, String partObjectName, InputStream inputStream) throws Exception {
        minioClient.putObject(PutObjectArgs.builder()
                .bucket(bucketName)
                .object(partObjectName)
                .stream(inputStream, inputStream.available(), -1)
                .build());
    }

    /**
     * 合并上传到 Minio 的分片
     */
    public ObjectWriteResponse mergeParts(String bucketName,String fileId, String extension, int totalParts) throws Exception {
        // 使用 Minio API 合并文件
        List<ComposeSource> parts = new ArrayList<>();
        // 将每个分片对象添加到 ComposeSource 列表中
        for (int i = 1; i <= totalParts; i++) {
            // 分片的对象名称
            String partObjectName = fileId + "_part_" + i + extension;
            // 需要指定 bucketName 和 objectName
            ComposeSource part = ComposeSource.builder()
                    .bucket(bucketName)
                    .object(partObjectName)
                    .build();
            parts.add(part);
        }
        // 合并文件到最终目标对象
        ObjectWriteResponse objectWriteResponse = minioClient.composeObject(ComposeObjectArgs.builder()
                .bucket(bucketName)
                .object(fileId + extension)
                .sources(parts)
                .build());
        // 删除所有分片对象
        for (int i = 1; i <= totalParts; i++) {
            String partObjectName = fileId + "_part_" + i + extension;
            try {
                minioClient.removeObject(
                        RemoveObjectArgs.builder()
                                .bucket(bucketName)
                                .object(partObjectName)
                                .build()
                );
                log.info("分片对象 {} 已成功删除", partObjectName);
            } catch (Exception e) {
                log.error("删除分片对象 {} 失败: {}", partObjectName, e.getMessage());
            }
        }
        return objectWriteResponse;
    }

    /**
     * 列出指定bucket中具有特定前缀的对象
     *
     * @param bucketName 存储桶名称
     * @param prefix     对象前缀
     * @return 对象名称列表
     */
    public List<String> listObjectsWithPrefix(String bucketName, String prefix) {
        List<String> objectNames = new ArrayList<>();
        try {
            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(bucketName)
                            .prefix(prefix + "/")
                            .recursive(true)
                            .build());

            for (Result<Item> result : results) {
                try {
                    Item item = result.get();
                    if (item.isDir()) {
                        continue;
                    }
                    objectNames.add(item.objectName());
                } catch (Exception e) {
                    log.error("处理对象时发生错误: {}", e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("列出对象时发生错误: {}", e.getMessage());
            throw new RuntimeException("获取对象列表失败", e);
        }
        return objectNames;
    }

}