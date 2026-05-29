package com.newapi.util;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.newapi.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class OptionValidator {

    public static final String[] COMPLETION_RATIO_META_KEYS = {
        "ModelPrice",
        "ModelRatio",
        "CompletionRatio",
        "CacheRatio",
        "CreateCacheRatio",
        "ImageRatio",
        "AudioRatio",
        "AudioCompletionRatio"
    };

    public void validateOption(String key, String value) {
        switch (key) {
            case "GroupRatio":
                validateGroupRatio(value);
                break;
            case "GroupGroupRatio":
                validateGroupGroupRatio(value);
                break;
            case "GroupSpecialUsableRules":
                validateGroupSpecialUsableRules(value);
                break;
            case "UserUsableGroups":
                validateUserUsableGroups(value);
                break;
            case "AutoGroups":
                validateAutoGroups(value);
                break;
            case "ModelPrice":
            case "ModelRatio":
            case "CompletionRatio":
            case "CacheRatio":
            case "CreateCacheRatio":
            case "ImageRatio":
            case "AudioRatio":
            case "AudioCompletionRatio":
            case "TopupGroupRatio":
                validateMapRatio(value);
                break;
            case "BillingMode":
                validateBillingMode(value);
                break;
            case "theme.frontend":
                validateTheme(value);
                break;
            default:
                break;
        }
    }

    private void validateGroupRatio(String jsonStr) {
        try {
            Map<String, Double> ratio = JSON.parseObject(jsonStr, new TypeReference<Map<String, Double>>() {});
            for (Map.Entry<String, Double> entry : ratio.entrySet()) {
                if (entry.getValue() < 0) {
                    throw new BusinessException("Group ratio must be >= 0 for key: " + entry.getKey());
                }
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Invalid GroupRatio format: " + e.getMessage());
        }
    }

    private void validateGroupGroupRatio(String jsonStr) {
        try {
            Map<String, Map<String, Double>> ratio = JSON.parseObject(jsonStr, new TypeReference<Map<String, Map<String, Double>>>() {});
            for (Map.Entry<String, Map<String, Double>> entry : ratio.entrySet()) {
                for (Map.Entry<String, Double> subEntry : entry.getValue().entrySet()) {
                    if (subEntry.getValue() < 0) {
                        throw new BusinessException("GroupGroupRatio must be >= 0 for key: " + entry.getKey() + "." + subEntry.getKey());
                    }
                }
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Invalid GroupGroupRatio format: " + e.getMessage());
        }
    }

    private void validateGroupSpecialUsableRules(String jsonStr) {
        try {
            JSON.parseObject(jsonStr, new TypeReference<Map<String, Map<String, String>>>() {});
        } catch (Exception e) {
            throw new BusinessException("Invalid GroupSpecialUsableRules format: " + e.getMessage());
        }
    }

    private void validateUserUsableGroups(String jsonStr) {
        try {
            JSON.parseObject(jsonStr, new TypeReference<Map<String, String>>() {});
        } catch (Exception e) {
            throw new BusinessException("Invalid UserUsableGroups format: " + e.getMessage());
        }
    }

    private void validateAutoGroups(String jsonStr) {
        try {
            JSON.parseArray(jsonStr, String.class);
        } catch (Exception e) {
            throw new BusinessException("Invalid AutoGroups format: " + e.getMessage());
        }
    }

    private void validateMapRatio(String jsonStr) {
        try {
            Map<String, Double> ratio = JSON.parseObject(jsonStr, new TypeReference<Map<String, Double>>() {});
            for (Map.Entry<String, Double> entry : ratio.entrySet()) {
                if (entry.getValue() < 0) {
                    throw new BusinessException("Ratio must be >= 0 for model: " + entry.getKey());
                }
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Invalid ratio format: " + e.getMessage());
        }
    }

    private void validateBillingMode(String value) {
        if (value == null) return;
        String mode = value.trim();
        if (!mode.isEmpty() && !mode.equals("0") && !mode.equals("1") && !mode.equals("2")) {
            throw new BusinessException("Invalid BillingMode, must be 0, 1, or 2");
        }
    }

    private void validateTheme(String value) {
        if (value == null) return;
        String theme = value.trim();
        if (!theme.isEmpty() && !theme.equals("default") && !theme.equals("classic")) {
            throw new BusinessException("Invalid theme, must be 'default' or 'classic'");
        }
    }

    public Map<String, Object> buildCompletionRatioMeta(Map<String, String> options) {
        Map<String, Object> meta = new HashMap<>();
        Map<String, Object> combined = new HashMap<>();

        for (String key : COMPLETION_RATIO_META_KEYS) {
            String value = options.get(key);
            if (value != null && !value.isEmpty()) {
                try {
                    Map<String, Object> map = JSON.parseObject(value, new TypeReference<Map<String, Object>>() {});
                    combined.putAll(map);
                } catch (Exception e) {
                    log.warn("Failed to parse option: " + key, e);
                }
            }
        }

        Map<String, CompletionRatioInfo> result = new HashMap<>();
        for (String model : combined.keySet()) {
            result.put(model, getCompletionRatioInfo(model));
        }

        return result;
    }

    private CompletionRatioInfo getCompletionRatioInfo(String model) {
        CompletionRatioInfo info = new CompletionRatioInfo();
        info.setRatio(getHardcodedCompletionModelRatio(model));
        info.setLocked(isHardcodedModelLocked(model));
        return info;
    }

    private double getHardcodedCompletionModelRatio(String name) {
        if (name.endsWith("-all") || name.contains("-gizmo-*")) {
            return 2;
        }
        if (name.startsWith("gpt-")) {
            if (name.startsWith("gpt-4o")) {
                if (name.equals("gpt-4o-2024-05-13")) {
                    return 3;
                }
                if (name.startsWith("gpt-4o-mini-tts")) {
                    return 20;
                }
                return 4;
            }
            if (name.startsWith("gpt-5")) {
                if (name.startsWith("gpt-5.4")) {
                    if (name.startsWith("gpt-5.4-nano")) {
                        return 6.25;
                    }
                    return 6;
                }
                return 8;
            }
            if (name.startsWith("gpt-4.5-preview")) {
                return 2;
            }
            if (name.startsWith("gpt-4-turbo") || name.endsWith("gpt-4-1106") || name.endsWith("gpt-4-1105")) {
                return 3;
            }
            return 2;
        }
        if (name.startsWith("o1") || name.startsWith("o3")) {
            return 4;
        }
        if (name.equals("chatgpt-4o-latest")) {
            return 3;
        }
        if (name.contains("claude-3") || name.contains("claude-sonnet-4") || name.contains("claude-opus-4") || name.contains("claude-haiku-4")) {
            return 5;
        }
        if (name.startsWith("gpt-3.5")) {
            if (name.equals("gpt-3.5-turbo") || name.endsWith("0125")) {
                return 3;
            }
            if (name.endsWith("1106")) {
                return 2;
            }
            return 4.0 / 3.0;
        }
        if (name.startsWith("gemini-")) {
            if (name.startsWith("gemini-1.5")) {
                return 4;
            } else if (name.startsWith("gemini-2.0")) {
                return 4;
            } else if (name.startsWith("gemini-2.5-pro")) {
                return 8;
            } else if (name.startsWith("gemini-2.5-flash")) {
                if (name.startsWith("gemini-2.5-flash-preview")) {
                    if (name.endsWith("-nothinking")) {
                        return 4;
                    }
                    return 3.5 / 0.15;
                }
                if (name.startsWith("gemini-2.5-flash-lite")) {
                    return 4;
                }
                return 2.5 / 0.3;
            } else if (name.startsWith("gemini-robotics-er-1.5")) {
                return 2.5 / 0.3;
            } else if (name.startsWith("gemini-3-pro")) {
                if (name.startsWith("gemini-3-pro-image")) {
                    return 60;
                }
                return 6;
            }
            return 4;
        }
        if (name.startsWith("command")) {
            switch (name) {
                case "command-r":
                    return 3;
                case "command-r-plus":
                    return 5;
                case "command-r-08-2024":
                    return 4;
                case "command-r-plus-08-2024":
                    return 4;
                default:
                    return 4;
            }
        }
        if (name.startsWith("ERNIE-Speed-") || name.startsWith("ERNIE-Lite-") || 
            name.startsWith("ERNIE-Character") || name.startsWith("ERNIE-Functions")) {
            return 2;
        }
        switch (name) {
            case "llama2-70b-4096":
                return 0.8 / 0.64;
            case "llama3-8b-8192":
                return 2;
            case "llama3-70b-8192":
                return 0.79 / 0.59;
        }
        return 1;
    }

    private boolean isHardcodedModelLocked(String name) {
        if (name.startsWith("gpt-4o") && name.equals("gpt-4o-2024-05-13")) {
            return true;
        }
        if (name.startsWith("gpt-5")) {
            return true;
        }
        if (name.startsWith("gpt-4.5-preview")) {
            return true;
        }
        if (name.startsWith("gpt-4-turbo") || name.endsWith("gpt-4-1106") || name.endsWith("gpt-4-1105")) {
            return true;
        }
        if (name.startsWith("o1") || name.startsWith("o3")) {
            return true;
        }
        if (name.equals("chatgpt-4o-latest")) {
            return true;
        }
        if (name.contains("claude-3") || name.contains("claude-sonnet-4") || name.contains("claude-opus-4") || name.contains("claude-haiku-4")) {
            return true;
        }
        if (name.startsWith("gpt-3.5")) {
            return true;
        }
        if (name.startsWith("mistral-")) {
            return true;
        }
        if (name.startsWith("command")) {
            return true;
        }
        if (name.startsWith("ERNIE-Speed-") || name.startsWith("ERNIE-Lite-") || 
            name.startsWith("ERNIE-Character") || name.startsWith("ERNIE-Functions")) {
            return true;
        }
        switch (name) {
            case "llama2-70b-4096":
            case "llama3-8b-8192":
            case "llama3-70b-8192":
                return true;
        }
        return false;
    }

    public static class CompletionRatioInfo {
        private double ratio;
        private boolean locked;

        public double getRatio() {
            return ratio;
        }

        public void setRatio(double ratio) {
            this.ratio = ratio;
        }

        public boolean isLocked() {
            return locked;
        }

        public void setLocked(boolean locked) {
            this.locked = locked;
        }
    }
}
