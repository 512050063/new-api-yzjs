
package com.newapi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.common.Result;
import com.newapi.entity.User;
import com.newapi.service.IUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/group")
@Tag(name = "分组管理", description = "分组管理接口")
public class GroupController {

    private final IUserService userService;

    @Operation(summary = "获取所有分组")
    @GetMapping("/")
    public Result<List<String>> getAllGroups() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(User::getGroup);
        wrapper.isNotNull(User::getGroup);
        wrapper.ne(User::getGroup, "");
        wrapper.groupBy(User::getGroup);
        List<User> users = userService.list(wrapper);
        List<String> groups = users.stream().map(User::getGroup).collect(Collectors.toList());
        return Result.ok(groups);
    }
}

