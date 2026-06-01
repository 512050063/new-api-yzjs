
package com.newapi.controller;

import com.newapi.common.Result;
import com.newapi.entity.User;
import com.newapi.entity.vo.PricingResponse;
import com.newapi.service.IPricingService;
import com.newapi.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "定价管理", description = "定价管理接口")
public class PricingController {

    private final IPricingService pricingService;
    private final IUserService userService;

    @Operation(summary = "获取定价信息")
    @GetMapping("/pricing")
    public Result<PricingResponse> getPricing() {
        String userGroup = getUserGroup();
        PricingResponse response = pricingService.getPricingResponse(userGroup);
        return Result.ok(response);
    }

    private String getUserGroup() {
        try {
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            if (principal != null && !(principal instanceof String && "anonymousUser".equals(principal))) {
                if (principal instanceof String) {
                    Long userId = Long.parseLong((String) principal);
                    User user = userService.getById(userId);
                    if (user != null && user.getGroup() != null) {
                        return user.getGroup();
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取用户分组失败", e);
        }
        return null;
    }
}

