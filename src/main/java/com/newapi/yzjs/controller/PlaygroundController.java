
package com.newapi.yzjs.controller;

import cn.hutool.json.ObjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.newapi.yzjs.entity.Token;
import com.newapi.yzjs.entity.User;
import com.newapi.relay.constant.RelayMode;
import com.newapi.security.SecurityUtils;
import com.newapi.yzjs.service.ITokenService;
import com.newapi.yzjs.service.IUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/pg")
@RequiredArgsConstructor
public class PlaygroundController {
    private final Gson gson = new Gson();
    private final com.newapi.yzjs.controller.RelayController relayController;
    private final IUserService userService;

    private final ITokenService tokenService;

    @PostMapping("/chat/completions")
    public void playgroundChatCompletions(HttpServletRequest request, HttpServletResponse response) {
        try {
            log.info("[Playground] Received playground chat completions request");
            log.info("[Playground] Request URI: {}", request.getRequestURI());
            log.info("[Playground] Request method: {}", request.getMethod());
            
            Long userId = SecurityUtils.getCurrentUserId();
            log.info("[Playground] Current userId: {}", userId);
            if (userId == null) {
                log.warn("[Playground] Unauthorized access: no user id");
                sendError(response, HttpStatus.UNAUTHORIZED, "未授权");
                return;
            }

            User user = userService.getById(userId);
            log.info("[Playground] User: {}", user);
            if (user == null) {
                log.warn("[Playground] User not found: {}", userId);
                sendError(response, HttpStatus.NOT_FOUND, "用户不存在");
                return;
            }

            String group = user.getGroup();
            if (group == null || group.isEmpty()) {
                group = "default";
            }

            Token tempToken = new Token();
            tempToken.setUserId(userId);
            tempToken.setName("playground-" + group);
            tempToken.setGroup(group);
            tempToken.setUnlimitedQuota(user.getQuota() == null || user.getQuota() < 0);

            request.setAttribute("token_id", null);
            request.setAttribute("token_name", tempToken.getName());
            request.setAttribute("user_id", userId);
            request.setAttribute("token_group", tempToken.getGroup());
            request.setAttribute("token_unlimited_quota", tempToken.getUnlimitedQuota());
            request.setAttribute("token_quota", user.getQuota() != null ? user.getQuota().longValue() : 0L);

            log.info("[Playground] User {} using playground with group: {}", userId, group);

            relayController.handleRelay(request, response, RelayMode.CHAT_COMPLETIONS);
            log.info("[Playground] Relay completed");

        } catch (Exception e) {
            log.error("[Playground] Error: {}", e.getMessage(), e);
            if (!response.isCommitted()) {
                sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
            }
        }
    }

    private void sendError(HttpServletResponse response, HttpStatus status, String message) {
        try {
            response.setStatus(status.value());
            response.setContentType("application/json; charset=UTF-8");
            String errorJson = String.format("{\"error\":{\"message\":\"%s\"}}", message);
            response.getWriter().write(errorJson);
        } catch (Exception e) {
            log.error("Failed to send error response: {}", e.getMessage());
        }
    }
}

