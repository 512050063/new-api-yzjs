
package com.newapi.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.common.PageEntity;
import com.newapi.common.PageResult;
import com.newapi.common.Result;
import com.newapi.entity.Log;
import com.newapi.entity.Model;
import com.newapi.entity.User;
import com.newapi.entity.dto.UserDto;
import com.newapi.entity.qo.UserQo;
import com.newapi.entity.vo.UserQuotaDataVo;
import com.newapi.entity.vo.UserVo;
import com.newapi.security.SecurityUtils;
import com.newapi.service.ILogService;
import com.newapi.service.IModelService;
import com.newapi.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user")
@Tag(name = "用户管理", description = "用户管理接口")
public class UserController {

    private final IUserService userService;
    private final IModelService modelService;
    private final ILogService logService;

    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public Result&lt;UserVo&gt; login(@RequestBody Map&lt;String, String&gt; params) {
        String username = params.get("username");
        String password = params.get("password");
        UserVo userVo = userService.login(username, password);
        return Result.ok(userVo);
    }

    @Operation(summary = "用户注册")
    @PostMapping("/register")
    public Result&lt;Boolean&gt; register(@RequestBody UserDto userDto) {
        boolean success = userService.register(userDto);
        return Result.ok(success);
    }

    @Operation(summary = "获取当前用户信息")
    @GetMapping("/current")
    public Result&lt;UserVo&gt; getCurrentUser() {
        UserVo userVo = userService.getCurrentUser();
        return Result.ok(userVo);
    }

    @Operation(summary = "根据ID获取用户信息")
    @GetMapping("/{id}")
    public Result&lt;UserVo&gt; getUserById(@PathVariable Long id) {
        UserVo userVo = userService.getUserById(id);
        return Result.ok(userVo);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/update")
    public Result&lt;Boolean&gt; updateUser(@RequestBody UserDto userDto) {
        boolean success = userService.updateUser(userDto);
        return Result.ok(success);
    }

    @Operation(summary = "修改密码")
    @PutMapping("/change-password")
    public Result&lt;Boolean&gt; changePassword(@RequestBody Map&lt;String, String&gt; params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        boolean success = userService.changePassword(oldPassword, newPassword);
        return Result.ok(success);
    }

    @Operation(summary = "分页查询用户列表")
    @PostMapping("/list")
    public Result&lt;PageResult&lt;UserVo&gt;&gt; getUserList(@RequestBody PageEntity&lt;UserQo&gt; page) {
        UserQo userQo = page.getEntity();

        LambdaQueryWrapper&lt;User&gt; wrapper = new LambdaQueryWrapper&lt;&gt;();
        wrapper.eq(ObjectUtil.isNotNull(userQo.getId()), User::getId, userQo.getId());
        wrapper.like(StrUtil.isNotBlank(userQo.getUsername()), User::getUsername, userQo.getUsername());
        wrapper.like(StrUtil.isNotBlank(userQo.getDisplayName()), User::getDisplayName, userQo.getDisplayName());
        wrapper.eq(ObjectUtil.isNotNull(userQo.getRole()), User::getRole, userQo.getRole());
        wrapper.eq(ObjectUtil.isNotNull(userQo.getStatus()), User::getStatus, userQo.getStatus());
        wrapper.like(StrUtil.isNotBlank(userQo.getEmail()), User::getEmail, userQo.getEmail());
        wrapper.eq(StrUtil.isNotBlank(userQo.getGroup()), User::getGroup, userQo.getGroup());
        wrapper.eq(StrUtil.isNotBlank(userQo.getAffCode()), User::getAffCode, userQo.getAffCode());
        wrapper.eq(ObjectUtil.isNotNull(userQo.getInviterId()), User::getInviterId, userQo.getInviterId());
        wrapper.orderByDesc(User::getId);

        Page&lt;User&gt; resultPage = userService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);

        List&lt;UserVo&gt; voList = resultPage.getRecords().stream().map(user -&gt; {
            UserVo vo = new UserVo();
            BeanUtils.copyProperties(user, vo);
            return vo;
        }).collect(Collectors.toList());

        PageResult&lt;UserVo&gt; pageResult = PageResult.of(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
        return Result.ok(pageResult);
    }

    @Operation(summary = "启用/禁用用户")
    @PutMapping("/{id}/status")
    public Result&lt;Boolean&gt; updateUserStatus(@PathVariable Long id, @RequestBody Map&lt;String, Integer&gt; params) {
        Integer status = params.get("status");
        boolean success = userService.updateUserStatus(id, status);
        return Result.ok(success);
    }

    @Operation(summary = "调整用户配额")
    @PutMapping("/{id}/quota/adjust")
    public Result&lt;Boolean&gt; adjustQuota(@PathVariable Long id, @RequestBody Map&lt;String, Integer&gt; params) {
        Integer quota = params.get("quota");
        boolean success = userService.adjustQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "覆盖用户配额")
    @PutMapping("/{id}/quota/override")
    public Result&lt;Boolean&gt; overrideQuota(@PathVariable Long id, @RequestBody Map&lt;String, Integer&gt; params) {
        Integer quota = params.get("quota");
        boolean success = userService.overrideQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "批量调整用户配额")
    @PutMapping("/batch/quota/adjust")
    public Result&lt;Boolean&gt; batchAdjustQuota(@RequestBody Map&lt;String, Object&gt; params) {
        List&lt;Long&gt; ids = (List&lt;Long&gt;) params.get("ids");
        Integer quota = (Integer) params.get("quota");
        boolean success = userService.batchAdjustQuota(ids, quota);
        return Result.ok(success);
    }

    @Operation(summary = "批量覆盖用户配额")
    @PutMapping("/batch/quota/override")
    public Result&lt;Boolean&gt; batchOverrideQuota(@RequestBody Map&lt;String, Object&gt; params) {
        List&lt;Long&gt; ids = (List&lt;Long&gt;) params.get("ids");
        Integer quota = (Integer) params.get("quota");
        boolean success = userService.batchOverrideQuota(ids, quota);
        return Result.ok(success);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result&lt;Boolean&gt; deleteUser(@PathVariable Long id) {
        boolean success = userService.deleteUser(id);
        return Result.ok(success);
    }

    @Operation(summary = "生成访问令牌")
    @PostMapping("/{id}/access-token")
    public Result&lt;String&gt; generateAccessToken(@PathVariable Long id) {
        String token = userService.generateAccessToken(id);
        return Result.ok(token);
    }

    @Operation(summary = "转账邀请配额到主配额")
    @PostMapping("/{id}/transfer-aff-quota")
    public Result&lt;Boolean&gt; transferAffQuotaToQuota(@PathVariable Long id, @RequestBody Map&lt;String, Integer&gt; params) {
        Integer quota = params.get("quota");
        boolean success = userService.transferAffQuotaToQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "获取邀请码")
    @GetMapping("/{id}/aff-code")
    public Result&lt;String&gt; getAffCode(@PathVariable Long id) {
        String affCode = userService.getAffCode(id);
        return Result.ok(affCode);
    }

    @Operation(summary = "获取当前用户可用的模型列表")
    @GetMapping("/models")
    public Result&lt;List&lt;String&gt;&gt; getUserModels() {
        Long userId = SecurityUtils.getCurrentUserId();

        LambdaQueryWrapper&lt;Model&gt; wrapper = new LambdaQueryWrapper&lt;&gt;();
        wrapper.eq(Model::getStatus, 1);
        wrapper.orderByDesc(Model::getId);

        List&lt;Model&gt; models = modelService.list(wrapper);

        List&lt;String&gt; modelNames = models.stream().map(Model::getModelName).collect(Collectors.toList());

        return Result.ok(modelNames);
    }

    @Operation(summary = "获取当前用户可用的分组（别名）")
    @GetMapping("/group")
    public Result&lt;List&lt;String&gt;&gt; getUserGroupsAlias() {
        List&lt;String&gt; groups = new ArrayList&lt;&gt;();
        return Result.ok(groups);
    }

    @Operation(summary = "获取当前用户可用的模型组")
    @GetMapping("/self/groups")
    public Result&lt;List&lt;String&gt;&gt; getUserGroups() {
        List&lt;String&gt; groups = new ArrayList&lt;&gt;();
        return Result.ok(groups);
    }
}

