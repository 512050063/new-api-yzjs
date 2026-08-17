
package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.service.IOptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "杂项接口", description = "首页、状态栏等公共接口")
public class MiscController {

    private final IOptionService optionService;

    @Operation(summary = "获取系统状态信息")
    @GetMapping("/status")
    public Result<Map<String, Object>> getStatus() {
        Map<String, Object> data = new HashMap<>();

        // 基本信息
        data.put("version", "1.0.0");
        data.put("system_name", "中转站 API");
        data.put("logo", "");
        data.put("footer_html", "");

        // 其他设置
        data.put("github_oauth", false);
        data.put("github_client_id", "");
        data.put("turnstile_check", false);
        data.put("turnstile_site_key", "");

        // 主题
        data.put("theme", "default");

        return Result.ok(data);
    }

    @Operation(summary = "获取首页内容")
    @GetMapping("/home_page_content")
    public Result<String> getHomePageContent() {
        return Result.ok("");
    }

    @Operation(summary = "获取公告")
    @GetMapping("/notice")
    public Result<String> getNotice() {
        return Result.ok("");
    }

    @Operation(summary = "获取关于页面内容")
    @GetMapping("/about")
    public Result<String> getAbout() {
        return Result.ok("");
    }

    @Operation(summary = "获取用户协议")
    @GetMapping("/user-agreement")
    public Result<String> getUserAgreement() {
        return Result.ok("");
    }

    @Operation(summary = "获取隐私政策")
    @GetMapping("/privacy-policy")
    public Result<String> getPrivacyPolicy() {
        return Result.ok("");
    }
}

