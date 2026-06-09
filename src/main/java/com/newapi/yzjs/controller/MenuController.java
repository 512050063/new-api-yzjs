
package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Menu;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.IMenuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/menu")
@Tag(name = "菜单管理", description = "菜单管理接口")
public class MenuController {

    private final IMenuService menuService;

    @Operation(summary = "获取当前用户的菜单")
    @GetMapping("/user/current")
    public Result<List<Menu>> getCurrentUserMenus() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Menu> menus = menuService.getMenusByUserId(userId);
        return Result.ok(menus);
    }

    @Operation(summary = "根据用户ID获取菜单")
    @GetMapping("/user/{userId}")
    public Result<List<Menu>> getMenusByUserId(@PathVariable Long userId) {
        List<Menu> menus = menuService.getMenusByUserId(userId);
        return Result.ok(menus);
    }

    @Operation(summary = "根据角色ID获取菜单")
    @GetMapping("/role/{roleId}")
    public Result<List<Menu>> getMenusByRoleId(@PathVariable Long roleId) {
        List<Menu> menus = menuService.getMenusByRoleId(roleId);
        return Result.ok(menus);
    }

    @Operation(summary = "获取所有菜单")
    @GetMapping("/list")
    public Result<List<Menu>> getAllMenus() {
        List<Menu> menus = menuService.getAllMenus();
        return Result.ok(menus);
    }

    @Operation(summary = "获取菜单树")
    @GetMapping("/tree")
    public Result<List<Menu>> getMenuTree() {
        List<Menu> menus = menuService.getMenuTree();
        return Result.ok(menus);
    }

    @Operation(summary = "根据ID获取菜单")
    @GetMapping("/{id}")
    public Result<Menu> getMenuById(@PathVariable Long id) {
        Menu menu = menuService.getById(id);
        return Result.ok(menu);
    }

    @Operation(summary = "创建菜单")
    @PostMapping("/create")
    public Result<Boolean> createMenu(@RequestBody Menu menu) {
        boolean success = menuService.createMenu(menu);
        return Result.ok(success);
    }

    @Operation(summary = "更新菜单")
    @PutMapping("/update")
    public Result<Boolean> updateMenu(@RequestBody Menu menu) {
        boolean success = menuService.updateMenu(menu);
        return Result.ok(success);
    }

    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteMenu(@PathVariable Long id) {
        boolean success = menuService.deleteMenu(id);
        return Result.ok(success);
    }
}
