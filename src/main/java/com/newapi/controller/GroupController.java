
package com.newapi.controller;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.TypeReference;
import com.newapi.common.Result;
import com.newapi.entity.User;
import com.newapi.security.SecurityUtils;
import com.newapi.service.IOptionService;
import com.newapi.service.IUserService;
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
    public Result&lt;List&lt;String&gt;&gt; getGroups() {
        String groupRatioStr = optionService.getOptionValue("GroupRatio", "{\"default\":1.0}");
        try {
            Map&lt;String, Double&gt; groupRatio = JSON.parseObject(groupRatioStr, new TypeReference&lt;Map&lt;String, Double&gt;&gt;() {});
            List&lt;String&gt; groups = new ArrayList&lt;&gt;(groupRatio.keySet());
            return Result.ok(groups);
        } catch (Exception e) {
            log.error("解析分组失败", e);
            return Result.ok(List.of("default"));
        }
    }

    @Operation(summary = "获取用户可用分组")
    @GetMapping("/user")
    public Result&lt;Map&lt;String, Map&lt;String, Object&gt;&gt;&gt; getUserGroups() {
        String userGroup = getUserGroup();
        Map&lt;String, Map&lt;String, Object&gt;&gt; usableGroups = new HashMap&lt;&gt;();

        Map&lt;String, String&gt; userUsableGroups = getUserUsableGroups(userGroup);
        Map&lt;String, Double&gt; groupRatio = getGroupRatio(userGroup);
        List&lt;String&gt; autoGroups = getAutoGroups(userGroup);

        for (String groupName : groupRatio.keySet()) {
            if (userUsableGroups.containsKey(groupName)) {
                Map&lt;String, Object&gt; groupInfo = new HashMap&lt;&gt;();
                groupInfo.put("ratio", groupRatio.get(groupName));
                groupInfo.put("desc", userUsableGroups.get(groupName));
                usableGroups.put(groupName, groupInfo);
            }
        }

        for (String autoGroup : autoGroups) {
            if (userUsableGroups.containsKey(autoGroup) &amp;&amp; !usableGroups.containsKey(autoGroup)) {
                Map&lt;String, Object&gt; groupInfo = new HashMap&lt;&gt;();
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
                if (user != null &amp;&amp; user.getGroup() != null) {
                    return user.getGroup();
                }
            }
        } catch (Exception e) {
            log.error("获取用户分组失败", e);
        }
        return null;
    }

    private Map&lt;String, Double&gt; getGroupRatio(String userGroup) {
        String groupRatioStr = optionService.getOptionValue("GroupRatio", "{\"default\":1.0}");
        try {
            Map&lt;String, Double&gt; groupRatio = JSON.parseObject(groupRatioStr, new TypeReference&lt;Map&lt;String, Double&gt;&gt;() {});
            
            String groupGroupRatioStr = optionService.getOptionValue("GroupGroupRatio", "{}");
            Map&lt;String, Map&lt;String, Double&gt;&gt; groupGroupRatio = JSON.parseObject(groupGroupRatioStr, new TypeReference&lt;Map&lt;String, Map&lt;String, Double&gt;&gt;&gt;() {});
            
            if (StringUtils.hasText(userGroup) &amp;&amp; groupGroupRatio.containsKey(userGroup)) {
                Map&lt;String, Double&gt; userGroupRatio = groupGroupRatio.get(userGroup);
                for (Map.Entry&lt;String, Double&gt; entry : userGroupRatio.entrySet()) {
                    groupRatio.put(entry.getKey(), entry.getValue());
                }
            }
            
            return groupRatio;
        } catch (Exception e) {
            log.error("解析分组比例失败", e);
            Map&lt;String, Double&gt; defaultRatio = new HashMap&lt;&gt;();
            defaultRatio.put("default", 1.0);
            return defaultRatio;
        }
    }

    private Map&lt;String, String&gt; getUserUsableGroups(String userGroup) {
        String usableGroupsStr = optionService.getOptionValue("UserUsableGroups", "{\"default\":\"默认分组\"}");
        try {
            Map&lt;String, String&gt; usableGroups = JSON.parseObject(usableGroupsStr, new TypeReference&lt;Map&lt;String, String&gt;&gt;() {});
            
            if (StringUtils.hasText(userGroup)) {
                usableGroups.put(userGroup, userGroup);
            }
            
            return usableGroups;
        } catch (Exception e) {
            log.error("解析可用分组失败", e);
            Map&lt;String, String&gt; defaultGroups = new HashMap&lt;&gt;();
            defaultGroups.put("default", "默认分组");
            return defaultGroups;
        }
    }

    private List&lt;String&gt; getAutoGroups(String userGroup) {
        String autoGroupsStr = optionService.getOptionValue("AutoGroups", "[\"default\"]");
        try {
            return JSON.parseObject(autoGroupsStr, new TypeReference&lt;List&lt;String&gt;&gt;() {});
        } catch (Exception e) {
            log.error("解析自动分组失败", e);
            return List.of("default");
        }
    }
}

