
package com.newapi.yzjs.security;

import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.Token;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.service.ITokenService;
import com.newapi.yzjs.service.IUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class TokenAuthFilter extends OncePerRequestFilter {

    private final ITokenService tokenService;
    private final IUserService userService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 检查是否已经有其他过滤器设置了认证信息
        if (SecurityContextHolder.getContext().getAuthentication() != null 
                && SecurityContextHolder.getContext().getAuthentication().isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String key = extractTokenKey(request);
        
        if (!StringUtils.hasText(key)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            Token token = tokenService.validateToken(key);
            
            User user = userService.getById(token.getUserId());
            if (user == null || user.getStatus() != Constants.USER_STATUS_ENABLED) {
                // 不要直接返回错误，继续让其他过滤器尝试
                filterChain.doFilter(request, response);
                return;
            }

            tokenService.updateAccessedTime(token.getId());

            request.setAttribute("token_id", token.getId());
            request.setAttribute("token_key", token.getKey());
            request.setAttribute("token_name", token.getName());
            request.setAttribute("user_id", token.getUserId());
            request.setAttribute("token_group", token.getGroup());
            request.setAttribute("token_unlimited_quota", token.getUnlimitedQuota());
            request.setAttribute("token_quota", token.getRemainQuota());
            request.setAttribute("token_model_limit_enabled", token.getModelLimitsEnabled());
            request.setAttribute("token_model_limit", token.getModelLimits());
            request.setAttribute("token_cross_group_retry", token.getCrossGroupRetry());
            filterChain.doFilter(request, response);
        } catch (Exception e) {
//            e.printStackTrace();
            log.warn("Token authentication failed: {}, will try other filters", e.getMessage());
            // 不要直接返回错误，继续让其他过滤器尝试
            filterChain.doFilter(request, response);
        }
    }

    private String extractTokenKey(HttpServletRequest request) {
        String key = request.getHeader("Authorization");
        
        if (StringUtils.hasText(key)) {
            if (key.startsWith("Bearer ") || key.startsWith("bearer ")) {
                key = key.substring(7).trim();
            }
            key = key.trim();
        }

        if (!StringUtils.hasText(key)) {
            key = request.getHeader("mj-api-secret");
            if (StringUtils.hasText(key)) {
                if (key.startsWith("Bearer ") || key.startsWith("bearer ")) {
                    key = key.substring(7).trim();
                }
                key = key.trim();
            }
        }

        if (!StringUtils.hasText(key)) {
            key = request.getParameter("key");
        }

//        if (StringUtils.hasText(key) && key.startsWith("sk-")) {
//            key = key.substring(3);
//        }

//        if (StringUtils.hasText(key) && key.contains("-")) {
//            key = key.split("-")[0];
//        }

        return key;
    }
}

