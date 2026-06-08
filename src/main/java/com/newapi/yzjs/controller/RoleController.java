
package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Role;
import com.newapi.yzjs.service.IRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/role")
@Tag(name = "角色管理", description = "角色管理接口")
public class RoleController {

    private final IRoleService roleService;

    @Operation(summary = "获取所有角色")
    @GetMapping("/list")
    public Result<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return Result.ok(roles);
    }

    @Operation(summary = "根据用户ID获取角色")
    @GetMapping("/user/{userId}")
    public Result<List<Role>> getRolesByUserId(@PathVariable Long userId) {
        List<Role> roles = roleService.getRolesByUserId(userId);
        return Result.ok(roles);
    }

    @Operation(summary = "根据ID获取角色")
    @GetMapping("/{id}")
    public Result<Role> getRoleById(@PathVariable Long id) {
        Role role = roleService.getById(id);
        return Result.ok(role);
    }

    @Operation(summary = "创建角色")
    @PostMapping("/create")
    public Result<Boolean> createRole(@RequestBody Role role) {
        boolean success = roleService.createRole(role);
        return Result.ok(success);
    }

    @Operation(summary = "更新角色")
    @PutMapping("/update")
    public Result<Boolean> updateRole(@RequestBody Role role) {
        boolean success = roleService.updateRole(role);
        return Result.ok(success);
    }

    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteRole(@PathVariable Long id) {
        boolean success = roleService.deleteRole(id);
        return Result.ok(success);
    }

    @Operation(summary = "为角色分配菜单")
    @PostMapping("/{roleId}/assign-menus")
    public Result<Boolean> assignMenusToRole(
            @PathVariable Long roleId,
            @RequestBody List<Long> menuIds) {
        boolean success = roleService.assignMenusToRole(roleId, menuIds);
        return Result.ok(success);
    }

    @Operation(summary = "获取角色的菜单ID列表")
    @GetMapping("/{roleId}/menu-ids")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        List<Long> menuIds = roleService.getMenuIdsByRoleId(roleId);
        return Result.ok(menuIds);
    }
}
