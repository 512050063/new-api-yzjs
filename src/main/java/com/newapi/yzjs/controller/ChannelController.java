
package com.newapi.yzjs.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.plugins.pagination.PageDTO;
import com.newapi.yzjs.common.PageEntity;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.dto.ChannelDto;
import com.newapi.yzjs.entity.dto.FetchModelsRequest;
import com.newapi.yzjs.entity.dto.MultiKeyManageRequest;
import com.newapi.yzjs.entity.qo.ChannelQo;
import com.newapi.yzjs.entity.vo.ChannelVo;
import com.newapi.yzjs.service.IChannelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/channel")
@Tag(name = "渠道管理", description = "渠道管理接口")
public class ChannelController {

    private final IChannelService channelService;

    @Operation(summary = "创建渠道")
    @PostMapping("/create")
    public Result<ChannelVo> createChannel(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.createChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "更新渠道")
    @PutMapping("/update")
    public Result<ChannelVo> updateChannel(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.updateChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "根据ID获取渠道详情")
    @GetMapping("/{id}")
    public Result<ChannelVo> getChannelById(@PathVariable Long id) {
        ChannelVo channelVo = channelService.getChannelById(id);
        return Result.ok(channelVo);
    }

    @Operation(summary = "删除渠道")
    @DeleteMapping("/{id}")
    public Result<Boolean> deleteChannel(@PathVariable Long id) {
        boolean success = channelService.deleteChannel(id);
        return Result.ok(success);
    }

    @Operation(summary = "批量删除渠道")
    @DeleteMapping("/batch")
    public Result<Boolean> batchDeleteChannels(@RequestBody Map<String, List<Long>> params) {
        List<Long> ids = params.get("ids");
        boolean success = channelService.batchDeleteChannels(ids);
        return Result.ok(success);
    }

    @Operation(summary = "分页查询渠道列表")
    @PostMapping("/list")
    public Result<Page<Channel>> getChannelList(@RequestBody PageEntity<ChannelQo> page) {
        ChannelQo channelQo = page.getEntity();
        if (channelQo == null) {
            channelQo =  new ChannelQo();
        }
        
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getId()), Channel::getId, channelQo.getId());
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getType()), Channel::getType, channelQo.getType());
        wrapper.like(StrUtil.isNotBlank(channelQo.getName()), Channel::getName, channelQo.getName());
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getStatus()), Channel::getStatus, channelQo.getStatus());
        wrapper.like(StrUtil.isNotBlank(channelQo.getGroup()), Channel::getGroup, channelQo.getGroup());
        wrapper.eq(StrUtil.isNotBlank(channelQo.getTag()), Channel::getTag, channelQo.getTag());
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getPriority()), Channel::getPriority, channelQo.getPriority());
        wrapper.orderByDesc(Channel::getPriority).orderByDesc(Channel::getId);

        Page<Channel> resultPage = channelService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);
        

        return Result.ok(resultPage);
    }

    @Operation(summary = "启用/禁用渠道")
    @PutMapping("/{id}/status")
    public Result<Boolean> updateChannelStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        boolean success = channelService.updateChannelStatus(id, status);
        return Result.ok(success);
    }

    @Operation(summary = "批量启用/禁用渠道")
    @PutMapping("/batch/status")
    public Result<Boolean> batchUpdateChannelStatus(@RequestBody Map<String, Object> params) {
        List<Long> ids = (List<Long>) params.get("ids");
        Integer status = (Integer) params.get("status");
        boolean success = channelService.batchUpdateChannelStatus(ids, status);
        return Result.ok(success);
    }

    @Operation(summary = "根据标签启用渠道")
    @PutMapping("/tag/{tag}/enable")
    public Result<Boolean> enableChannelByTag(@PathVariable String tag) {
        boolean success = channelService.enableChannelByTag(tag);
        return Result.ok(success);
    }

    @Operation(summary = "根据标签禁用渠道")
    @PutMapping("/tag/{tag}/disable")
    public Result<Boolean> disableChannelByTag(@PathVariable String tag) {
        boolean success = channelService.disableChannelByTag(tag);
        return Result.ok(success);
    }

    @Operation(summary = "测试渠道")
    @GetMapping("/test/{id}")
    public Result<Integer> testChannel(@PathVariable Long id) {
        Integer responseTime = channelService.testChannel(id);
        return Result.ok(responseTime);
    }

    @Operation(summary = "搜索渠道")
    @PostMapping("/search")
    public Result<List<ChannelVo>> searchChannels(@RequestBody Map<String, Object> params) {
        String keyword = (String) params.get("keyword");
        String group = (String) params.get("group");
        String model = (String) params.get("model");
        Integer status = params.get("status") != null ? (Integer) params.get("status") : null;
        Integer type = params.get("type") != null ? (Integer) params.get("type") : null;

        List<ChannelVo> channelList = channelService.searchChannels(keyword, group, model, status, type);
        return Result.ok(channelList);
    }

    @Operation(summary = "获取所有标签")
    @PostMapping("/tags")
    public Result<Page<String>> getTags(@RequestBody PageEntity<Object> page) {
        int offset = (page.getPageNum() - 1) * page.getPageSize();
        List<String> tags = channelService.getTags(offset, page.getPageSize());
        long total = channelService.countTags();
        PageDTO pageDTO = new PageDTO();
        pageDTO.setRecords(tags);
        pageDTO.setTotal(total);
        return Result.ok(pageDTO);
    }

    @Operation(summary = "批量设置渠道标签")
    @PutMapping("/batch/tag")
    public Result<Boolean> batchSetTag(@RequestBody Map<String, Object> params) {
        List<Long> ids = (List<Long>) params.get("ids");
        String tag = (String) params.get("tag");
        boolean success = channelService.batchSetTag(ids, tag);
        return Result.ok(success);
    }

    @Operation(summary = "按类型统计渠道数量")
    @GetMapping("/statistics/type")
    public Result<Map<Long, Long>> countChannelsByType() {
        Map<Long, Long> statistics = channelService.countChannelsByType();
        return Result.ok(statistics);
    }

    @Operation(summary = "获取上游模型列表")
    @PostMapping("/fetch_models")
    public Result<List<String>> fetchModels(@RequestBody FetchModelsRequest request) {
        List<String> models = channelService.fetchModels(request.getBaseUrl(), request.getType(), request.getKey());
        return Result.ok(models);
    }

    @Operation(summary = "根据渠道ID获取上游模型列表")
    @GetMapping("/fetch_upstream_models/{id}")
    public Result<List<String>> fetchUpstreamModels(@PathVariable Long id) {
        List<String> models = channelService.fetchUpstreamModels(id);
        return Result.ok(models);
    }

    @Operation(summary = "复制渠道")
    @PostMapping("/copy/{id}")
    public Result<Long> copyChannel(@PathVariable Long id, @RequestParam(required = false, defaultValue = "_复制") String suffix, @RequestParam(required = false, defaultValue = "true") Boolean resetBalance) {
        Long newChannelId = channelService.copyChannel(id, suffix, resetBalance);
        return Result.ok(newChannelId);
    }

    @Operation(summary = "删除所有禁用的渠道")
    @DeleteMapping("/delete_disabled")
    public Result<Integer> deleteDisabledChannels() {
        int count = channelService.deleteDisabledChannels();
        return Result.ok(count);
    }

    @Operation(summary = "更新渠道余额")
    @PostMapping("/update_balance/{id}")
    public Result<Void> updateChannelBalance(@PathVariable Long id) {
        channelService.updateChannelBalance(id);
        return Result.ok();
    }

    @Operation(summary = "多密钥管理")
    @PostMapping("/multi_key/manage")
    public Result<Object> manageMultiKeys(@RequestBody MultiKeyManageRequest request) {
        Object result = channelService.manageMultiKeys(request);
        return Result.ok(result);
    }

    @Operation(summary = "获取标签的模型")
    @GetMapping("/tag_models")
    public Result<String> getTagModels(@RequestParam String tag) {
        String models = channelService.getTagModels(tag);
        return Result.ok(models);
    }

    @Operation(summary = "编辑标签渠道")
    @PostMapping("/edit_tag_channels")
    public Result<Boolean> editChannelByTag(@RequestBody Map<String, Object> params) {
        String tag = (String) params.get("tag");
        String newTag = (String) params.get("new_tag");
        String modelMapping = (String) params.get("model_mapping");
        String models = (String) params.get("models");
        String groups = (String) params.get("groups");
        Long priority = params.get("priority") != null ? Long.valueOf(params.get("priority").toString()) : null;
        Integer weight = params.get("weight") != null ? Integer.valueOf(params.get("weight").toString()) : null;
        String paramOverride = (String) params.get("param_override");
        String headerOverride = (String) params.get("header_override");
        
        boolean success = channelService.editChannelByTag(tag, newTag, modelMapping, models, groups, priority, weight, paramOverride, headerOverride);
        return Result.ok(success);
    }

    @Operation(summary = "获取所有可用模型")
    @GetMapping("/all_models")
    public Result<List<String>> getAllModels() {
        List<String> models = channelService.getAllModels();
        return Result.ok(models);
    }

    @Operation(summary = "获取所有分组")
    @GetMapping("/all_groups")
    public Result<List<String>> getAllGroups() {
        List<String> groups = channelService.getAllGroups();
        return Result.ok(groups);
    }

    // ===================== 新的接口路径，与 Golang 参考项目一致 =====================

    @Operation(summary = "获取渠道列表（新路径）")
    @GetMapping("/")
    public Result<List<ChannelVo>> getAllChannels() {
        List<Channel> channels = channelService.list();
        List<ChannelVo> vos = channels.stream()
                .map(channel -> {
                    ChannelVo vo = new ChannelVo();
                    BeanUtils.copyProperties(channel, vo);
                    if (channel.getCreatedAt() != null) {
                        vo.setCreatedAt(channel.getCreatedAt());
                    }
                    if (channel.getUpdatedAt() != null) {
                        vo.setUpdatedAt(channel.getUpdatedAt());
                    }
                    return vo;
                })
                .collect(Collectors.toList());
        return Result.ok(vos);
    }

    @Operation(summary = "添加渠道（新路径）")
    @PostMapping("/")
    public Result<ChannelVo> addChannel(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.createChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "更新渠道（新路径）")
    @PutMapping("/")
    public Result<ChannelVo> updateChannelV2(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.updateChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "搜索渠道（新路径）")
    @GetMapping("/search")
    public Result<List<ChannelVo>> searchChannelsV2(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String group,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type) {
        List<ChannelVo> channelList = channelService.searchChannels(keyword, group, model, status, type);
        return Result.ok(channelList);
    }

    @Operation(summary = "测试所有渠道")
    @GetMapping("/test")
    public Result<List<Map<String, Object>>> testAllChannels() {
        List<Map<String, Object>> results = channelService.testAllChannels();
        return Result.ok(results);
    }

    @Operation(summary = "更新所有渠道余额")
    @GetMapping("/update_balance")
    public Result<Void> updateAllChannelsBalance() {
        channelService.updateAllChannelsBalance();
        return Result.ok();
    }

    @Operation(summary = "获取所有模型")
    @GetMapping("/models")
    public Result<List<String>> channelListModels(HttpServletRequest request) {
        Boolean limit_enabled= (Boolean) request.getAttribute("token_model_limit_enabled");
        String  modelLimits = (String) request.getAttribute("token_model_limit");
        if (limit_enabled != null && limit_enabled ) {
            List<String> list = Arrays.asList(modelLimits.split(","));
            return Result.ok(list);
        }
        List<String> models = channelService.getAllModels();
        return Result.ok(models);
    }

    @Operation(summary = "获取启用的模型")
    @GetMapping("/models_enabled")
    public Result<List<String>> enabledListModels() {
        List<String> models = channelService.getEnabledModels();
        return Result.ok(models);
    }

    @Operation(summary = "禁用标签渠道")
    @PostMapping("/tag/disabled")
    public Result<Boolean> disableTagChannels(@RequestBody Map<String, Object> params) {
        String tag = (String) params.get("tag");
        boolean success = channelService.disableTagChannels(tag);
        return Result.ok(success);
    }

    @Operation(summary = "启用标签渠道")
    @PostMapping("/tag/enabled")
    public Result<Boolean> enableTagChannels(@RequestBody Map<String, Object> params) {
        String tag = (String) params.get("tag");
        boolean success = channelService.enableTagChannels(tag);
        return Result.ok(success);
    }

    @Operation(summary = "编辑标签渠道")
    @PutMapping("/tag")
    public Result<Boolean> editTagChannels(@RequestBody Map<String, Object> params) {
        boolean success = channelService.editTagChannels(params);
        return Result.ok(success);
    }

//    @Operation(summary = "获取标签模型")
//    @GetMapping("/tag/models")
//    public Result<String> getTagModels(@RequestParam String tag) {
//        String models = channelService.getTagModels(tag);
//        return Result.ok(models);
//    }

    @Operation(summary = "获取渠道密钥")
    @PostMapping("/{id}/key")
    public Result<String> getChannelKey(@PathVariable Long id) {
        String key = channelService.getChannelKey(id);
        return Result.ok(key);
    }

    @Operation(summary = "修复渠道能力")
    @PostMapping("/fix")
    public Result<Map<String, Object>> fixChannelsAbilities() {
        Map<String, Object> result = channelService.fixChannelsAbilities();
        return Result.ok(result);
    }

    @Operation(summary = "批量设置渠道标签(新路径)")
    @PostMapping("/batch/tag")
    public Result<Boolean> batchSetTagNew(@RequestBody Map<String, Object> params) {
        List<Long> ids = (List<Long>) params.get("ids");
        String tag = (String) params.get("tag");
        boolean success = channelService.batchSetTag(ids, tag);
        return Result.ok(success);
    }

    @Operation(summary = "删除禁用的渠道(新路径)")
    @DeleteMapping("/disabled")
    public Result<Integer> deleteDisabledChannelsNew() {
        int count = channelService.deleteDisabledChannels();
        return Result.ok(count);
    }
}

