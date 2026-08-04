
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.yzjs.common.PageEntity;
import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Token;
import com.newapi.yzjs.entity.dto.TokenDto;
import com.newapi.yzjs.entity.qo.TokenQo;
import com.newapi.yzjs.entity.vo.TokenVo;

import com.newapi.yzjs.security.SecurityUtils;
import com.newapi.yzjs.service.ITokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/token")
@Tag(name = "令牌管理", description = "令牌管理接口")
public class TokenController {

    private final ITokenService tokenService;

    @Operation(summary = "创建令牌")
    @PostMapping("/create")
    public Result<TokenVo> createToken(@RequestBody TokenDto tokenDto) {
        TokenVo tokenVo = tokenService.createToken(tokenDto);
        return Result.ok(tokenVo);
    }

    @Operation(summary = "更新令牌")
    @PutMapping("/update")
    public Result<TokenVo> updateToken(@RequestBody TokenDto tokenDto) {
        TokenVo tokenVo = tokenService.updateToken(tokenDto);
        return Result.ok(tokenVo);
    }

    @Operation(summary = "更新令牌状态")
    @PutMapping("/status")
    public Result<TokenVo> updateTokenStatus(@RequestBody TokenDto tokenDto) {
        TokenVo tokenVo = tokenService.updateTokenStatus(tokenDto);
        return Result.ok(tokenVo);
    }

    @Operation(summary = "根据ID获取令牌详情")
    @GetMapping("/{id}")
    public Result<TokenVo> getTokenById(@PathVariable Long id) {
        TokenVo tokenVo = tokenService.getTokenById(id);
        return Result.ok(tokenVo);
    }

    @Operation(summary = "根据ID获取令牌完整信息（包含密钥）")
    @GetMapping("/{id}/key")
    public Result<TokenVo> getTokenByIdWithKey(@PathVariable Long id) {
        TokenVo tokenVo = tokenService.getTokenByIdWithKey(id);
        return Result.ok(tokenVo);
    }

    @Operation(summary = "删除令牌")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteToken(@PathVariable Long id) {
        boolean success = tokenService.deleteToken(id);
        return Result.ok(success);
    }

    @Operation(summary = "批量删除令牌")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDeleteTokens(@RequestBody Map<String, List<Long>> params) {
        List<Long> ids = params.get("ids");
        boolean success = tokenService.batchDeleteTokens(ids);
        return Result.ok(success);
    }

    @Operation(summary = "批量获取令牌密钥")
    @PostMapping("/batch/keys")
    public Result<Map<Long, String>> getTokenKeysByIds(@RequestBody Map<String, List<Long>> params) {
        List<Long> ids = params.get("ids");
        Map<Long, String> keys = tokenService.getTokenKeysByIds(ids);
        return Result.ok(keys);
    }

    @Operation(summary = "分页查询当前用户的令牌列表")
    @PostMapping("/list")
    public Result<Page<TokenVo>> getCurrentUserTokenList(@RequestBody PageEntity<TokenQo> page) {
        TokenQo tokenQo = page.getEntity();
        if (tokenQo == null) {
            tokenQo = new TokenQo();
        }
        Long userId = SecurityUtils.getCurrentUserId();
        
        LambdaQueryWrapper<Token> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Token::getUserId, userId);
        wrapper.eq(ObjectUtil.isNotNull(tokenQo.getId()), Token::getId, tokenQo.getId());
        wrapper.like(StrUtil.isNotBlank(tokenQo.getName()), Token::getName, tokenQo.getName());
        wrapper.eq(ObjectUtil.isNotNull(tokenQo.getStatus()), Token::getStatus, tokenQo.getStatus());
        wrapper.eq(StrUtil.isNotBlank(tokenQo.getGroup()), Token::getGroup, tokenQo.getGroup());
        wrapper.orderByDesc(Token::getId);

        Page<Token> resultPage = tokenService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);
        
        Page<TokenVo> voPage = new Page<>(resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
        voPage.setRecords(resultPage.getRecords().stream().map(token -> {
            TokenVo vo = new TokenVo();
            BeanUtils.copyProperties(token, vo);
            if (token.getKey() != null) {
                vo.setKey(tokenService.maskTokenKey(token.getKey()));
            }
            return vo;
        }).collect(Collectors.toList()));
        
        return Result.ok(voPage);
    }

    @Operation(summary = "搜索当前用户的令牌")
    @PostMapping("/search")
    public Result<Page<TokenVo>> searchCurrentUserTokens(@RequestBody PageEntity<TokenQo> page) {
        TokenQo tokenQo = page.getEntity();
        Long userId = SecurityUtils.getCurrentUserId();
        
        int offset = (page.getPageNum() - 1) * page.getPageSize();
        List<TokenVo> tokenList = tokenService.searchCurrentUserTokens(
            tokenQo.getKeyword(), 
            tokenQo.getTokenKey(), 
            offset, 
            page.getPageSize()
        );
        long total = tokenService.countSearchCurrentUserTokens(
            tokenQo.getKeyword(), 
            tokenQo.getTokenKey()
        );

        Page<TokenVo> resultPage = new Page<>(page.getPageNum(), page.getPageSize(), total);
        resultPage.setRecords(tokenList);
        return Result.ok(resultPage);
    }

    @Operation(summary = "增加令牌配额")
    @PutMapping("/{id}/quota/increase")
    public Result<Boolean> increaseTokenQuota(@PathVariable Long id, @RequestBody Map<String, BigDecimal> params) {
        BigDecimal quota = params.get("quota");
        boolean success = tokenService.increaseTokenQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "减少令牌配额")
    @PutMapping("/{id}/quota/decrease")
    public Result<Boolean> decreaseTokenQuota(@PathVariable Long id, @RequestBody Map<String, BigDecimal> params) {
        BigDecimal quota = params.get("quota");
        boolean success = tokenService.decreaseTokenQuota(id, quota);
        return Result.ok(success);
    }

    @Operation(summary = "覆盖令牌配额")
    @PutMapping("/{id}/quota/override")
    public Result<Boolean> overrideTokenQuota(@PathVariable Long id, @RequestBody Map<String, BigDecimal> params) {
        BigDecimal quota = params.get("quota");
        boolean success = tokenService.overrideTokenQuota(id, quota);
        return Result.ok(success);
    }
}

