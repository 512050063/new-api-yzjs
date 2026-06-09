
package com.newapi.yzjs.service;

import com.newapi.yzjs.dto.openai.Usage;

import com.newapi.util.JsonUtil;
import com.newapi.yzjs.relay.common.RelayInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class LogInfoGenerator {

    private void appendRequestPath(HttpServletRequest request, RelayInfo relayInfo, Map<String, Object> other) {
        if (other == null) {
            return;
        }
        if (request != null && request.getRequestURI() != null && !request.getRequestURI().isEmpty()) {
            other.put("request_path", request.getRequestURI());
            return;
        }
        if (relayInfo != null && relayInfo.getRequestPath() != null && !relayInfo.getRequestPath().isEmpty()) {
            String path = relayInfo.getRequestPath();
            int idx = path.indexOf('?');
            if (idx != -1) {
                path = path.substring(0, idx);
            }
            other.put("request_path", path);
        }
    }

    public Map<String, Object> generateTextOtherInfo(HttpServletRequest request, RelayInfo relayInfo,
                                                     BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
            Integer cacheTokens, BigDecimal cacheRatio, BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> other = new HashMap<>();
        other.put("model_ratio", modelRatio);
        other.put("group_ratio", groupRatio);
        other.put("completion_ratio", completionRatio);
        other.put("cache_tokens", cacheTokens);
        other.put("cache_ratio", cacheRatio);
        other.put("model_price", modelPrice);
        other.put("user_group_ratio", userGroupRatio);
        
        if (relayInfo != null && relayInfo.getFirstResponseTime() != null) {
            other.put("frt", relayInfo.getFirstResponseTime());
        }

        Map<String, Object> adminInfo = new HashMap<>();
        other.put("admin_info", adminInfo);

        appendRequestPath(request, relayInfo, other);

        return other;
    }

    public String generateTextOtherInfoAsJson(HttpServletRequest request, RelayInfo relayInfo,
                                              BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
            Integer cacheTokens, BigDecimal cacheRatio, BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> info = generateTextOtherInfo(request, relayInfo, modelRatio, groupRatio,
                completionRatio, cacheTokens, cacheRatio, modelPrice, userGroupRatio);
        return JsonUtil.toJson(info);
    }

    public Map<String, Object> generateClaudeOtherInfo(HttpServletRequest request, RelayInfo relayInfo,
                                                       BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
            Integer cacheTokens, BigDecimal cacheRatio,
            Integer cacheCreationTokens, BigDecimal cacheCreationRatio,
            Integer cacheCreationTokens5m, BigDecimal cacheCreationRatio5m,
            Integer cacheCreationTokens1h, BigDecimal cacheCreationRatio1h,
                                                       BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> info = generateTextOtherInfo(request, relayInfo, modelRatio, groupRatio,
                completionRatio, cacheTokens, cacheRatio, modelPrice, userGroupRatio);
        info.put("claude", true);
        info.put("cache_creation_tokens", cacheCreationTokens);
        info.put("cache_creation_ratio", cacheCreationRatio);
        
        if (cacheCreationTokens5m != null && cacheCreationTokens5m != 0) {
            info.put("cache_creation_tokens_5m", cacheCreationTokens5m);
            info.put("cache_creation_ratio_5m", cacheCreationRatio5m);
        }
        if (cacheCreationTokens1h != null && cacheCreationTokens1h != 0) {
            info.put("cache_creation_tokens_1h", cacheCreationTokens1h);
            info.put("cache_creation_ratio_1h", cacheCreationRatio1h);
        }
        
        return info;
    }

    public String generateClaudeOtherInfoAsJson(HttpServletRequest request, RelayInfo relayInfo,
                                                BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
            Integer cacheTokens, BigDecimal cacheRatio,
            Integer cacheCreationTokens, BigDecimal cacheCreationRatio,
            Integer cacheCreationTokens5m, BigDecimal cacheCreationRatio5m,
            Integer cacheCreationTokens1h, BigDecimal cacheCreationRatio1h,
                                                BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> info = generateClaudeOtherInfo(request, relayInfo, modelRatio, groupRatio,
                completionRatio, cacheTokens, cacheRatio, cacheCreationTokens, cacheCreationRatio,
                cacheCreationTokens5m, cacheCreationRatio5m, cacheCreationTokens1h,
                cacheCreationRatio1h, modelPrice, userGroupRatio);
        return JsonUtil.toJson(info);
    }

    public Map<String, Object> generateAudioOtherInfo(HttpServletRequest request, RelayInfo relayInfo, Usage usage,
                                                      BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
                                                      BigDecimal audioRatio, BigDecimal audioCompletionRatio,
                                                      BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> info = generateTextOtherInfo(request, relayInfo, modelRatio, groupRatio,
                completionRatio, 0, BigDecimal.ZERO, modelPrice, userGroupRatio);
        info.put("audio", true);
        
        if (usage != null) {
            if (usage.getPromptTokensDetails() != null) {
                info.put("audio_input", usage.getPromptTokensDetails().getAudioTokens());
                info.put("text_input", usage.getPromptTokensDetails().getTextTokens());
            }
            if (usage.getCompletionTokensDetails() != null) {
                info.put("audio_output", usage.getCompletionTokensDetails().getAudioTokens());
                info.put("text_output", usage.getCompletionTokensDetails().getTextTokens());
            }
        }
        
        info.put("audio_ratio", audioRatio);
        info.put("audio_completion_ratio", audioCompletionRatio);
        
        return info;
    }

    public String generateAudioOtherInfoAsJson(HttpServletRequest request, RelayInfo relayInfo, Usage usage,
                                               BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
                                               BigDecimal audioRatio, BigDecimal audioCompletionRatio,
                                               BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> info = generateAudioOtherInfo(request, relayInfo, usage, modelRatio, groupRatio,
                completionRatio, audioRatio, audioCompletionRatio, modelPrice, userGroupRatio);
        return JsonUtil.toJson(info);
    }

    public Map<String, Object> generateWssOtherInfo(HttpServletRequest request, RelayInfo relayInfo, Usage usage,
                                                    BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
                                                    BigDecimal audioRatio, BigDecimal audioCompletionRatio,
                                                    BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> info = generateTextOtherInfo(request, relayInfo, modelRatio, groupRatio,
                completionRatio, 0, BigDecimal.ZERO, modelPrice, userGroupRatio);
        info.put("ws", true);
        
        if (usage != null) {
            if (usage.getPromptTokensDetails() != null) {
                info.put("audio_input", usage.getPromptTokensDetails().getAudioTokens());
                info.put("text_input", usage.getPromptTokensDetails().getTextTokens());
            }
            if (usage.getCompletionTokensDetails() != null) {
                info.put("audio_output", usage.getCompletionTokensDetails().getAudioTokens());
                info.put("text_output", usage.getCompletionTokensDetails().getTextTokens());
            }
        }
        
        info.put("audio_ratio", audioRatio);
        info.put("audio_completion_ratio", audioCompletionRatio);
        
        return info;
    }

    public String generateWssOtherInfoAsJson(HttpServletRequest request, RelayInfo relayInfo, Usage usage,
                                             BigDecimal modelRatio, BigDecimal groupRatio, BigDecimal completionRatio,
                                             BigDecimal audioRatio, BigDecimal audioCompletionRatio,
                                             BigDecimal modelPrice, BigDecimal userGroupRatio) {
        Map<String, Object> info = generateWssOtherInfo(request, relayInfo, usage, modelRatio, groupRatio,
                completionRatio, audioRatio, audioCompletionRatio, modelPrice, userGroupRatio);
        return JsonUtil.toJson(info);
    }

    public Map<String, Object> generateMjOtherInfo(RelayInfo relayInfo, Map<String, Object> priceData) {
        Map<String, Object> other = new HashMap<>();
        
        if (priceData != null) {
            if (priceData.containsKey("model_price")) {
                other.put("model_price", priceData.get("model_price"));
            }
            if (priceData.containsKey("group_ratio_info")) {
                Object groupRatioInfo = priceData.get("group_ratio_info");
                if (groupRatioInfo instanceof Map) {
                    Map<?, ?> groupRatioMap = (Map<?, ?>) groupRatioInfo;
                    if (groupRatioMap.containsKey("group_ratio")) {
                        other.put("group_ratio", groupRatioMap.get("group_ratio"));
                    }
                    if (groupRatioMap.containsKey("has_special_ratio") && 
                        Boolean.TRUE.equals(groupRatioMap.get("has_special_ratio"))) {
                        if (groupRatioMap.containsKey("group_special_ratio")) {
                            other.put("user_group_ratio", groupRatioMap.get("group_special_ratio"));
                        }
                    }
                }
            }
        }
        
        appendRequestPath(null, relayInfo, other);
        
        return other;
    }

    public String generateMjOtherInfoAsJson(RelayInfo relayInfo, Map<String, Object> priceData) {
        Map<String, Object> info = generateMjOtherInfo(relayInfo, priceData);
        return JsonUtil.toJson(info);
    }

    public void injectTieredBillingInfo(Map<String, Object> other, RelayInfo relayInfo, Map<String, Object> result) {
        if (relayInfo == null || other == null) {
            return;
        }
        
        Map<String, Object> snap = (Map<String, Object>) relayInfo.getContext("tiered_billing_snapshot");
        if (snap == null) {
            return;
        }
        
        other.put("billing_mode", "tiered_expr");
        
        if (snap.containsKey("expr_string")) {
            String exprString = (String) snap.get("expr_string");
            other.put("expr_b64", Base64.getEncoder().encodeToString(exprString.getBytes()));
        }
        
        if (result != null && result.containsKey("matched_tier")) {
            other.put("matched_tier", result.get("matched_tier"));
        }
    }
}

