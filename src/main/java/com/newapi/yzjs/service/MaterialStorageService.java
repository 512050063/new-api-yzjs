package com.newapi.yzjs.service;

import com.newapi.exception.BusinessException;
import com.newapi.yzjs.util.MinioProperties;
import com.newapi.yzjs.util.MinioUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 素材存储服务：上传参考图/视频到 MinIO，返回上游可直接 GET 的公网直链。
 * 直链前缀通过 minio.public-url 配置，本地与云端部署只改配置即可。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialStorageService {

    private static final DateTimeFormatter DATE_DIR = DateTimeFormatter.ofPattern("yyyy/MM/dd");

    private final MinioUtil minioUtil;
    private final MinioProperties properties;

    /**
     * 上传素材并返回公网直链。
     */
    public String upload(MultipartFile file) {
        return uploadMeta(file).get("url");
    }

    /**
     * 上传素材并返回公网直链与完整对象名（含日期目录）。
     */
    public Map<String, String> uploadMeta(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new BusinessException("素材文件不能为空");
        String contentType = file.getContentType();
        if (!isAllowed(contentType)) {
            throw new BusinessException("不支持的素材类型: " + contentType + "，仅允许图片/视频/音频");
        }
        String original = file.getOriginalFilename();
        String ext = extensionOf(original, contentType);
        if (ext == null) throw new BusinessException("无法确定素材文件扩展名");

        String objectName = "materials/" + LocalDate.now().format(DATE_DIR) + "/" + UUID.randomUUID() + ext;
        try {
            minioUtil.uploadFile(properties.getBucket(), file, objectName, contentType);
            Map<String, String> meta = new LinkedHashMap<>();
            meta.put("url", toPublicUrl(properties.getBucket(), objectName));
            meta.put("object_name", objectName);
            return meta;
        } catch (Exception e) {
            log.error("素材上传失败 object={}", objectName, e);
            throw new BusinessException("素材上传失败: " + e.getMessage());
        }
    }

    /**
     * 返回公网直链。public-url 未配置时回退到 minio.url。
     */
    public String toPublicUrl(String bucket, String objectName) {
        String prefix = StringUtils.hasText(properties.getPublicUrl())
                ? properties.getPublicUrl() : properties.getUrl();
        if (prefix == null) throw new BusinessException("未配置 minio.public-url");
        String base = prefix.replaceAll("/+$", "");
        String b = bucket == null ? properties.getBucket() : bucket;
        String o = objectName.startsWith("/") ? objectName.substring(1) : objectName;
        return base + "/" + b + "/" + o;
    }

    private boolean isAllowed(String contentType) {
        if (contentType == null) return false;
        String lower = contentType.toLowerCase();
        return lower.startsWith("image/") || lower.startsWith("video/") || lower.startsWith("audio/");
    }

    private String extensionOf(String originalName, String contentType) {
        String ext = null;
        if (originalName != null) {
            int dot = originalName.lastIndexOf('.');
            if (dot >= 0 && dot < originalName.length() - 1) {
                ext = originalName.substring(dot).toLowerCase();
            }
        }
        if (ext == null && contentType != null) {
            String lower = contentType.toLowerCase();
            if (lower.contains("jpeg")) ext = ".jpg";
            else if (lower.contains("png")) ext = ".png";
            else if (lower.contains("webp")) ext = ".webp";
            else if (lower.contains("gif")) ext = ".gif";
            else if (lower.contains("mp4")) ext = ".mp4";
            else if (lower.contains("mov")) ext = ".mov";
            else if (lower.contains("webm")) ext = ".webm";
            else if (lower.contains("mp3")) ext = ".mp3";
            else if (lower.contains("wav")) ext = ".wav";
            else if (lower.contains("ogg")) ext = ".ogg";
        }
        return ext;
    }
}
