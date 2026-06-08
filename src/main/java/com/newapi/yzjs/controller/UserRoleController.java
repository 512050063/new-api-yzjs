
package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.service.IUserRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/user-role")
@Tag(name = "用户角色管理", description = "用户角色管理接口")
public class UserRoleController {

    private final IUserRoleService userRoleService;

    @Operation(summary = "为用户分配角色")
    @PostMapping("/user/{userId}/assign-roles")
    public Result<Boolean> assignRolesToUser(
            @PathVariable Long userId,
            @RequestBody List<Long> roleIds) {
        boolean success = userRoleService.assignRolesToUser(userId, roleIds);
        return Result.ok(success);
    }

    @Operation(summary = "获取用户的角色ID列表")
    @GetMapping("/user/{userId}/role-ids")
    public Result<List<Long>> getRoleIdsByUserId(@PathVariable Long userId) {
        List<Long> roleIds = userRoleService.getRoleIdsByUserId(userId);
        return Result.ok(roleIds);
    }
}
