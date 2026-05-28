
package com.newapi.controller;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.newapi.common.PageEntity;
import com.newapi.common.PageResult;
import com.newapi.common.Result;
import com.newapi.entity.Channel;
import com.newapi.entity.dto.ChannelDto;
import com.newapi.entity.dto.FetchModelsRequest;
import com.newapi.entity.dto.MultiKeyManageRequest;
import com.newapi.entity.qo.ChannelQo;
import com.newapi.entity.vo.ChannelVo;
import com.newapi.service.IChannelService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;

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
    public Result&lt;ChannelVo&gt; createChannel(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.createChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "更新渠道")
    @PutMapping("/update")
    public Result&lt;ChannelVo&gt; updateChannel(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.updateChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "根据ID获取渠道详情")
    @GetMapping("/{id}")
    public Result&lt;ChannelVo&gt; getChannelById(@PathVariable Long id) {
        ChannelVo channelVo = channelService.getChannelById(id);
        return Result.ok(channelVo);
    }

    @Operation(summary = "删除渠道")
    @DeleteMapping("/{id}")
    public Result&lt;Boolean&gt; deleteChannel(@PathVariable Long id) {
        boolean success = channelService.deleteChannel(id);
        return Result.ok(success);
    }

    @Operation(summary = "批量删除渠道")
    @DeleteMapping("/batch")
    public Result&lt;Boolean&gt; batchDeleteChannels(@RequestBody Map&lt;String, List&lt;Long&gt;&gt; params) {
        List&lt;Long&gt; ids = params.get("ids");
        boolean success = channelService.batchDeleteChannels(ids);
        return Result.ok(success);
    }

    @Operation(summary = "分页查询渠道列表")
    @PostMapping("/list")
    public Result&lt;PageResult&lt;ChannelVo&gt;&gt; getChannelList(@RequestBody PageEntity&lt;ChannelQo&gt; page) {
        ChannelQo channelQo = page.getEntity();
        
        LambdaQueryWrapper&lt;Channel&gt; wrapper = new LambdaQueryWrapper&lt;&gt;();
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getId()), Channel::getId, channelQo.getId());
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getType()), Channel::getType, channelQo.getType());
        wrapper.like(StrUtil.isNotBlank(channelQo.getName()), Channel::getName, channelQo.getName());
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getStatus()), Channel::getStatus, channelQo.getStatus());
        wrapper.like(StrUtil.isNotBlank(channelQo.getGroup()), Channel::getGroup, channelQo.getGroup());
        wrapper.eq(StrUtil.isNotBlank(channelQo.getTag()), Channel::getTag, channelQo.getTag());
        wrapper.eq(ObjectUtil.isNotNull(channelQo.getPriority()), Channel::getPriority, channelQo.getPriority());
        wrapper.orderByDesc(Channel::getPriority).orderByDesc(Channel::getId);

        Page&lt;Channel&gt; resultPage = channelService.page(Page.of(page.getPageNum(), page.getPageSize()), wrapper);
        
        List&lt;ChannelVo&gt; voList = resultPage.getRecords().stream().map(channel -&gt; {
            ChannelVo vo = new ChannelVo();
            BeanUtils.copyProperties(channel, vo);
            if (channel.getCreatedAt() != null) {
                vo.setCreatedAt(channel.getCreatedAt());
            }
            if (channel.getUpdatedAt() != null) {
                vo.setUpdatedAt(channel.getUpdatedAt());
            }
            return vo;
        }).collect(Collectors.toList());
        
        PageResult&lt;ChannelVo&gt; pageResult = PageResult.of(voList, resultPage.getTotal(), resultPage.getCurrent(), resultPage.getSize());
        return Result.ok(pageResult);
    }

    @Operation(summary = "启用/禁用渠道")
    @PutMapping("/{id}/status")
    public Result&lt;Boolean&gt; updateChannelStatus(@PathVariable Long id, @RequestBody Map&lt;String, Integer&gt; params) {
        Integer status = params.get("status");
        boolean success = channelService.updateChannelStatus(id, status);
        return Result.ok(success);
    }

    @Operation(summary = "批量启用/禁用渠道")
    @PutMapping("/batch/status")
    public Result&lt;Boolean&gt; batchUpdateChannelStatus(@RequestBody Map&lt;String, Object&gt; params) {
        List&lt;Long&gt; ids = (List&lt;Long&gt;) params.get("ids");
        Integer status = (Integer) params.get("status");
        boolean success = channelService.batchUpdateChannelStatus(ids, status);
        return Result.ok(success);
    }

    @Operation(summary = "根据标签启用渠道")
    @PutMapping("/tag/{tag}/enable")
    public Result&lt;Boolean&gt; enableChannelByTag(@PathVariable String tag) {
        boolean success = channelService.enableChannelByTag(tag);
        return Result.ok(success);
    }

    @Operation(summary = "根据标签禁用渠道")
    @PutMapping("/tag/{tag}/disable")
    public Result&lt;Boolean&gt; disableChannelByTag(@PathVariable String tag) {
        boolean success = channelService.disableChannelByTag(tag);
        return Result.ok(success);
    }

    @Operation(summary = "测试渠道")
    @GetMapping("/test/{id}")
    public Result&lt;Integer&gt; testChannel(@PathVariable Long id) {
        Integer responseTime = channelService.testChannel(id);
        return Result.ok(responseTime);
    }

    @Operation(summary = "搜索渠道")
    @PostMapping("/search")
    public Result&lt;List&lt;ChannelVo&gt;&gt; searchChannels(@RequestBody Map&lt;String, Object&gt; params) {
        String keyword = (String) params.get("keyword");
        String group = (String) params.get("group");
        String model = (String) params.get("model");
        Integer status = params.get("status") != null ? (Integer) params.get("status") : null;
        Integer type = params.get("type") != null ? (Integer) params.get("type") : null;

        List&lt;ChannelVo&gt; channelList = channelService.searchChannels(keyword, group, model, status, type);
        return Result.ok(channelList);
    }

    @Operation(summary = "获取所有标签")
    @PostMapping("/tags")
    public Result&lt;PageResult&lt;String&gt;&gt; getTags(@RequestBody PageEntity&lt;Object&gt; page) {
        int offset = (page.getPageNum() - 1) * page.getPageSize();
        List&lt;String&gt; tags = channelService.getTags(offset, page.getPageSize());
        long total = channelService.countTags();

        PageResult&lt;String&gt; pageResult = PageResult.of(tags, total, page.getPageNum(), page.getPageSize());
        return Result.ok(pageResult);
    }

    @Operation(summary = "批量设置渠道标签")
    @PutMapping("/batch/tag")
    public Result&lt;Boolean&gt; batchSetTag(@RequestBody Map&lt;String, Object&gt; params) {
        List&lt;Long&gt; ids = (List&lt;Long&gt;) params.get("ids");
        String tag = (String) params.get("tag");
        boolean success = channelService.batchSetTag(ids, tag);
        return Result.ok(success);
    }

    @Operation(summary = "按类型统计渠道数量")
    @GetMapping("/statistics/type")
    public Result&lt;Map&lt;Long, Long&gt;&gt; countChannelsByType() {
        Map&lt;Long, Long&gt; statistics = channelService.countChannelsByType();
        return Result.ok(statistics);
    }

    @Operation(summary = "获取上游模型列表")
    @PostMapping("/fetch_models")
    public Result&lt;List&lt;String&gt;&gt; fetchModels(@RequestBody FetchModelsRequest request) {
        List&lt;String&gt; models = channelService.fetchModels(request.getBaseUrl(), request.getType(), request.getKey());
        return Result.ok(models);
    }

    @Operation(summary = "根据渠道ID获取上游模型列表")
    @GetMapping("/fetch_upstream_models/{id}")
    public Result&lt;List&lt;String&gt;&gt; fetchUpstreamModels(@PathVariable Long id) {
        List&lt;String&gt; models = channelService.fetchUpstreamModels(id);
        return Result.ok(models);
    }

    @Operation(summary = "复制渠道")
    @PostMapping("/copy/{id}")
    public Result&lt;Long&gt; copyChannel(@PathVariable Long id, @RequestParam(required = false, defaultValue = "_复制") String suffix, @RequestParam(required = false, defaultValue = "true") Boolean resetBalance) {
        Long newChannelId = channelService.copyChannel(id, suffix, resetBalance);
        return Result.ok(newChannelId);
    }

    @Operation(summary = "删除所有禁用的渠道")
    @DeleteMapping("/delete_disabled")
    public Result&lt;Integer&gt; deleteDisabledChannels() {
        int count = channelService.deleteDisabledChannels();
        return Result.ok(count);
    }

    @Operation(summary = "更新渠道余额")
    @PostMapping("/update_balance/{id}")
    public Result&lt;Void&gt; updateChannelBalance(@PathVariable Long id) {
        channelService.updateChannelBalance(id);
        return Result.ok();
    }

    @Operation(summary = "多密钥管理")
    @PostMapping("/multi_key/manage")
    public Result&lt;Object&gt; manageMultiKeys(@RequestBody MultiKeyManageRequest request) {
        Object result = channelService.manageMultiKeys(request);
        return Result.ok(result);
    }

    @Operation(summary = "获取标签的模型")
    @GetMapping("/tag_models")
    public Result&lt;String&gt; getTagModels(@RequestParam String tag) {
        String models = channelService.getTagModels(tag);
        return Result.ok(models);
    }

    @Operation(summary = "编辑标签渠道")
    @PostMapping("/edit_tag_channels")
    public Result&lt;Boolean&gt; editChannelByTag(@RequestBody Map&lt;String, Object&gt; params) {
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
    public Result&lt;List&lt;String&gt;&gt; getAllModels() {
        List&lt;String&gt; models = channelService.getAllModels();
        return Result.ok(models);
    }

    @Operation(summary = "获取所有分组")
    @GetMapping("/all_groups")
    public Result&lt;List&lt;String&gt;&gt; getAllGroups() {
        List&lt;String&gt; groups = channelService.getAllGroups();
        return Result.ok(groups);
    }

    // ===================== 新的接口路径，与 Golang 参考项目一致 =====================

    @Operation(summary = "获取渠道列表（新路径）")
    @GetMapping("/")
    public Result&lt;List&lt;ChannelVo&gt;&gt; getAllChannels() {
        List&lt;Channel&gt; channels = channelService.list();
        List&lt;ChannelVo&gt; vos = channels.stream()
                .map(channel -&gt; {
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
    public Result&lt;ChannelVo&gt; addChannel(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.createChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "更新渠道（新路径）")
    @PutMapping("/")
    public Result&lt;ChannelVo&gt; updateChannelV2(@RequestBody ChannelDto channelDto) {
        ChannelVo channelVo = channelService.updateChannel(channelDto);
        return Result.ok(channelVo);
    }

    @Operation(summary = "搜索渠道（新路径）")
    @GetMapping("/search")
    public Result&lt;List&lt;ChannelVo&gt;&gt; searchChannelsV2(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String group,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer type) {
        List&lt;ChannelVo&gt; channelList = channelService.searchChannels(keyword, group, model, status, type);
        return Result.ok(channelList);
    }

    @Operation(summary = "测试所有渠道")
    @GetMapping("/test")
    public Result&lt;List&lt;Map&lt;String, Object&gt;&gt;&gt; testAllChannels() {
        List&lt;Map&lt;String, Object&gt;&gt; results = channelService.testAllChannels();
        return Result.ok(results);
    }

    @Operation(summary = "更新所有渠道余额")
    @GetMapping("/update_balance")
    public Result&lt;Void&gt; updateAllChannelsBalance() {
        channelService.updateAllChannelsBalance();
        return Result.ok();
    }

    @Operation(summary = "获取所有模型")
    @GetMapping("/models")
    public Result&lt;List&lt;String&gt;&gt; channelListModels() {
        List&lt;String&gt; models = channelService.getAllModels();
        return Result.ok(models);
    }

    @Operation(summary = "获取启用的模型")
    @GetMapping("/models_enabled")
    public Result&lt;List&lt;String&gt;&gt; enabledListModels() {
        List&lt;String&gt; models = channelService.getEnabledModels();
        return Result.ok(models);
    }

    @Operation(summary = "禁用标签渠道")
    @PostMapping("/tag/disabled")
    public Result&lt;Boolean&gt; disableTagChannels(@RequestBody Map&lt;String, Object&gt; params) {
        String tag = (String) params.get("tag");
        boolean success = channelService.disableTagChannels(tag);
        return Result.ok(success);
    }

    @Operation(summary = "启用标签渠道")
    @PostMapping("/tag/enabled")
    public Result&lt;Boolean&gt; enableTagChannels(@RequestBody Map&lt;String, Object&gt; params) {
        String tag = (String) params.get("tag");
        boolean success = channelService.enableTagChannels(tag);
        return Result.ok(success);
    }

    @Operation(summary = "编辑标签渠道")
    @PutMapping("/tag")
    public Result&lt;Boolean&gt; editTagChannels(@RequestBody Map&lt;String, Object&gt; params) {
        boolean success = channelService.editTagChannels(params);
        return Result.ok(success);
    }

//    @Operation(summary = "获取标签模型")
//    @GetMapping("/tag/models")
//    public Result&lt;String&gt; getTagModels(@RequestParam String tag) {
//        String models = channelService.getTagModels(tag);
//        return Result.ok(models);
//    }

    @Operation(summary = "获取渠道密钥")
    @PostMapping("/{id}/key")
    public Result&lt;String&gt; getChannelKey(@PathVariable Long id) {
        String key = channelService.getChannelKey(id);
        return Result.ok(key);
    }

    @Operation(summary = "修复渠道能力")
    @PostMapping("/fix")
    public Result&lt;Map&lt;String, Object&gt;&gt; fixChannelsAbilities() {
        Map&lt;String, Object&gt; result = channelService.fixChannelsAbilities();
        return Result.ok(result);
    }

    @Operation(summary = "批量设置渠道标签(新路径)")
    @PostMapping("/batch/tag")
    public Result&lt;Boolean&gt; batchSetTagNew(@RequestBody Map&lt;String, Object&gt; params) {
        List&lt;Long&gt; ids = (List&lt;Long&gt;) params.get("ids");
        String tag = (String) params.get("tag");
        boolean success = channelService.batchSetTag(ids, tag);
        return Result.ok(success);
    }

    @Operation(summary = "删除禁用的渠道(新路径)")
    @DeleteMapping("/disabled")
    public Result&lt;Integer&gt; deleteDisabledChannelsNew() {
        int count = channelService.deleteDisabledChannels();
        return Result.ok(count);
    }
}

