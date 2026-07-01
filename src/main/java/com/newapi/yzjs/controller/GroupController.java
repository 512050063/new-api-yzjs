
package com.newapi.yzjs.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.User;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.IOptionService;
import com.newapi.yzjs.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/group")
@Tag(name = "分组管理", description = "分组管理接口")
public class GroupController {

    private final IOptionService optionService;
    private final IUserService userService;

    @Operation(summary = "获取所有分组")
    @GetMapping("/")
    public Result<List<String>> getGroups() {
        String groupRatioStr = optionService.getOptionValue("GroupRatio", "{\"default\":1.0}");
        try {
            Map<String, Double> groupRatio = JSON.parseObject(groupRatioStr, new TypeReference<Map<String, Double>>() {});
            if (groupRatio == null || groupRatio.isEmpty()) {
                return Result.ok(List.of("default"));
            }
            List<String> groups = new ArrayList<>(groupRatio.keySet());
            return Result.ok(groups);
        } catch (Exception e) {
            log.error("解析分组失败", e);
            return Result.ok(List.of("default"));
        }
    }

    @Operation(summary = "获取用户可用分组")
    @GetMapping("/user")
    public Result<Map<String, Map<String, Object>>> getUserGroups() {
        String userGroup = getUserGroup();
        Map<String, Map<String, Object>> usableGroups = new HashMap<>();

        Map<String, String> userUsableGroups = getUserUsableGroups(userGroup);
        Map<String, Double> groupRatio = getGroupRatio(userGroup);
        List<String> autoGroups = getAutoGroups(userGroup);

        for (String groupName : groupRatio.keySet()) {
            if (userUsableGroups.containsKey(groupName)) {
                Map<String, Object> groupInfo = new HashMap<>();
                groupInfo.put("ratio", groupRatio.get(groupName));
                groupInfo.put("desc", userUsableGroups.get(groupName));
                usableGroups.put(groupName, groupInfo);
            }
        }

        for (String autoGroup : autoGroups) {
            if (userUsableGroups.containsKey(autoGroup) && !usableGroups.containsKey(autoGroup)) {
                Map<String, Object> groupInfo = new HashMap<>();
                groupInfo.put("ratio", "自动");
                groupInfo.put("desc", userUsableGroups.get(autoGroup));
                usableGroups.put(autoGroup, groupInfo);
            }
        }

        return Result.ok(usableGroups);
    }

    private String getUserGroup() {
        try {
            Long userId = SecurityUtils.getCurrentUserId();
            if (userId != null) {
                User user = userService.getById(userId);
                if (user != null && user.getGroup() != null) {
                    return user.getGroup();
                }
            }
        } catch (Exception e) {
            log.error("获取用户分组失败", e);
        }
        return null;
    }

    private Map<String, Double> getGroupRatio(String userGroup) {
        String groupRatioStr = optionService.getOptionValue("GroupRatio", "{\"default\":1.0}");
        try {
            Map<String, Double> groupRatio = JSON.parseObject(groupRatioStr, new TypeReference<Map<String, Double>>() {});
            if (groupRatio == null || groupRatio.isEmpty()) {
                groupRatio = defaultGroupRatio();
            }
            
            String groupGroupRatioStr = optionService.getOptionValue("GroupGroupRatio", "{}");
            Map<String, Map<String, Double>> groupGroupRatio = JSON.parseObject(groupGroupRatioStr, new TypeReference<Map<String, Map<String, Double>>>() {});
            if (groupGroupRatio == null) {
                groupGroupRatio = Collections.emptyMap();
            }
            
            if (StringUtils.hasText(userGroup) && groupGroupRatio.containsKey(userGroup)) {
                Map<String, Double> userGroupRatio = groupGroupRatio.get(userGroup);
                if (userGroupRatio != null) {
                    for (Map.Entry<String, Double> entry : userGroupRatio.entrySet()) {
                        groupRatio.put(entry.getKey(), entry.getValue());
                    }
                }
            }
            
            return groupRatio;
        } catch (Exception e) {
            log.error("解析分组比例失败", e);
            return defaultGroupRatio();
        }
    }

    private Map<String, String> getUserUsableGroups(String userGroup) {
        String usableGroupsStr = optionService.getOptionValue("UserUsableGroups", "{\"default\":\"默认分组\"}");
        try {
            Map<String, String> usableGroups = JSON.parseObject(usableGroupsStr, new TypeReference<Map<String, String>>() {});
            if (usableGroups == null || usableGroups.isEmpty()) {
                usableGroups = defaultUserUsableGroups();
            }
            
            if (StringUtils.hasText(userGroup)) {
                usableGroups.put(userGroup, userGroup);
            }
            
            return usableGroups;
        } catch (Exception e) {
            log.error("解析可用分组失败", e);
            Map<String, String> defaultGroups = new HashMap<>();
            defaultGroups.put("default", "默认分组");
            return defaultGroups;
        }
    }

    private List<String> getAutoGroups(String userGroup) {
        String autoGroupsStr = optionService.getOptionValue("AutoGroups", "[\"default\"]");
        try {
            List<String> autoGroups = JSON.parseObject(autoGroupsStr, new TypeReference<List<String>>() {});
            if (autoGroups == null || autoGroups.isEmpty()) {
                return defaultAutoGroups();
            }
            return autoGroups;
        } catch (Exception e) {
            log.error("解析自动分组失败", e);
            return defaultAutoGroups();
        }
    }

    private Map<String, Double> defaultGroupRatio() {
        Map<String, Double> defaultRatio = new LinkedHashMap<>();
        defaultRatio.put("default", 1.0);
        return defaultRatio;
    }

    private Map<String, String> defaultUserUsableGroups() {
        Map<String, String> defaultGroups = new LinkedHashMap<>();
        defaultGroups.put("default", "\u9ed8\u8ba4\u5206\u7ec4");
        return defaultGroups;
    }

    private List<String> defaultAutoGroups() {
        return List.of("default");
    }
}
