package com.newapi.yzjs.controller;

import com.newapi.yzjs.service.MaterialStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 素材上传接口：上传参考图/视频/音频到对象存储，返回上游可直接 GET 的公网直链。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/v1/materials")
@Tag(name = "素材（公开）", description = "任务型媒体参考素材上传")
public class MaterialController {

    private final MaterialStorageService storageService;

    @Operation(summary = "上传参考素材，返回公网直链")
    @PostMapping("/upload")
    public Map<String, Object> upload(@RequestParam("file") MultipartFile file) {
        Map<String, String> meta = storageService.uploadMeta(file);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", meta.get("url"));
        result.put("object_name", meta.get("object_name"));
        return result;
    }
}
