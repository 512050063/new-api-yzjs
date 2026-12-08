package com.newapi.yzjs.util;

import io.minio.MinioClient;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author LuHengGuang
 * @since 2024-11-08 下午4:19
 * @description Minio 实体类
 **/
@Data
@Configuration
@ConfigurationProperties(prefix = "minio")
public class MinioProperties {

    @Schema(description = "账号")
    private String accessKey;

    @Schema(description = "密码")
    private String secretKey;

    @Schema(description = "安装路径")
    private String url;

    @Schema(description = "桶名称")
    private String bucket;

    @Schema(description = "对外可访问的直链前缀，用于生成素材公网URL；留空则使用 url")
    private String publicUrl;

    @Bean
    public MinioClient minioClient() {
        return MinioClient.builder()
                .endpoint(url)
                .credentials(accessKey, secretKey)
                .build();
    }

}