package com.newapi.yzjs.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.mapper.PricingMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 暴露倍率接口：供其他站点同步本站定价。
 * 默认关闭，通过 price-source.expose-ratio-config=true 开启；关闭时返回 403。
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/api")
@Tag(name = "倍率接口暴露", description = "对外暴露本站模型倍率配置")
public class RatioConfigController {

    private final PricingMapper pricingMapper;

    @Value("${price-source.expose-ratio-config:false}")
    private boolean exposeEnabled;

    @Operation(summary = "获取本站倍率配置")
    @GetMapping("/ratio_config")
    public Map<String, Object> ratioConfig(HttpServletResponse response) throws IOException {
        if (!exposeEnabled) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            return Map.of("error", "ratio config is not exposed");
        }
        List<Pricing> list = pricingMapper.selectList(new LambdaQueryWrapper<Pricing>().eq(Pricing::getDeleted, 0));
        Map<String, Object> modelRatio = new LinkedHashMap<>();
        Map<String, Object> completionRatio = new LinkedHashMap<>();
        for (Pricing p : list) {
            if (p.getModelRatio() != null) modelRatio.put(p.getModelName(), p.getModelRatio());
            if (p.getCompletionRatio() != null) completionRatio.put(p.getModelName(), p.getCompletionRatio());
        }
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("model_ratio", modelRatio);
        result.put("completion_ratio", completionRatio);
        return result;
    }
}
