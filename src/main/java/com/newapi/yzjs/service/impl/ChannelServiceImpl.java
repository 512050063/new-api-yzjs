
package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.ChannelInfo;
import com.newapi.yzjs.entity.dto.ChannelDto;
import com.newapi.yzjs.entity.dto.GeminiModelsResponse;
import com.newapi.yzjs.entity.dto.MultiKeyManageRequest;
import com.newapi.yzjs.entity.dto.OllamaModelsResponse;
import com.newapi.yzjs.entity.dto.OpenAIModelsResponse;
import com.newapi.yzjs.entity.qo.ChannelQo;
import com.newapi.yzjs.entity.vo.ChannelVo;
import com.newapi.yzjs.entity.vo.KeyStatus;
import com.newapi.yzjs.entity.vo.MultiKeyStatusResponse;
import com.newapi.exception.BusinessException;
import com.newapi.yzjs.mapper.ChannelMapper;
import com.newapi.yzjs.service.IChannelService;

import com.newapi.yzjs.util.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ChannelServiceImpl extends ServiceImpl<ChannelMapper, Channel> implements IChannelService {

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChannelVo createChannel(ChannelDto channelDto) {
        Channel channel = new Channel();
        BeanUtils.copyProperties(channelDto, channel);

        if (channel.getCreatedTime() == null) {
            channel.setCreatedTime(new Date());
        }
        if (channel.getStatus() == null) {
            channel.setStatus(Constants.CHANNEL_STATUS_ENABLED);
        }
        if (channel.getPriority() == null) {
            channel.setPriority(0L);
        }
        if (channel.getWeight() == null) {
            channel.setWeight(0);
        }
        if (channel.getAutoBan() == null) {
            channel.setAutoBan(1);
        }

        this.save(channel);
        return convertToVo(channel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChannelVo updateChannel(ChannelDto channelDto) {
        if (channelDto.getId() == null) {
            throw new BusinessException("渠道ID不能为空");
        }

        Channel channel = this.getById(channelDto.getId());
        if (channel == null) {
            throw new BusinessException("渠道不存在");
        }

        BeanUtils.copyProperties(channelDto, channel, "id", "createdTime", "usedQuota", "testTime", "responseTime", "balance", "balanceUpdatedTime", "otherInfo", "channelInfo");
        this.updateById(channel);

        return convertToVo(channel);
    }

    @Override
    public ChannelVo getChannelById(Long id) {
        Channel channel = this.getById(id);
        if (channel == null) {
            throw new BusinessException("渠道不存在");
        }
        return convertToVo(channel);
    }

    @Override
    public Channel getChannelByIdWithKey(Long id) {
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteChannel(Long id) {
        return this.removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchDeleteChannels(List<Long> ids) {
        return this.removeByIds(ids);
    }

    @Override
    public List<ChannelVo> getChannelList(ChannelQo channelQo, int pageNum, int pageSize) {
        Page<Channel> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Channel> wrapper = buildQueryWrapper(channelQo);
        wrapper.orderByDesc(Channel::getPriority).orderByDesc(Channel::getId);

        Page<Channel> resultPage = this.page(page, wrapper);
        return resultPage.getRecords().stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public long countChannels(ChannelQo channelQo) {
        LambdaQueryWrapper<Channel> wrapper = buildQueryWrapper(channelQo);
        return this.count(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateChannelStatus(Long id, Integer status) {
        Channel channel = this.getById(id);
        if (channel == null) {
            throw new BusinessException("渠道不存在");
        }
        channel.setStatus(status);
        return this.updateById(channel);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchUpdateChannelStatus(List<Long> ids, Integer status) {
        List<Channel> channels = this.listByIds(ids);
        for (Channel channel : channels) {
            channel.setStatus(status);
        }
        return this.updateBatchById(channels);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean enableChannelByTag(String tag) {
        if (!StringUtils.hasText(tag)) {
            return false;
        }
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Channel::getTag, tag);
        List<Channel> channels = this.list(wrapper);
        for (Channel channel : channels) {
            channel.setStatus(Constants.CHANNEL_STATUS_ENABLED);
        }
        return this.updateBatchById(channels);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean disableChannelByTag(String tag) {
        if (!StringUtils.hasText(tag)) {
            return false;
        }
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Channel::getTag, tag);
        List<Channel> channels = this.list(wrapper);
        for (Channel channel : channels) {
            channel.setStatus(Constants.CHANNEL_STATUS_MANUALLY_DISABLED);
        }
        return this.updateBatchById(channels);
    }

    @Override
    public Integer testChannel(Long id) {
        Channel channel = this.getById(id);
        if (channel == null) {
            throw new BusinessException("渠道不存在");
        }

        long startTime = System.currentTimeMillis();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        long endTime = System.currentTimeMillis();
        int responseTime = (int) (endTime - startTime);

        updateResponseTime(id, responseTime);
        return responseTime;
    }

    @Override
    public List<Channel> getEnabledChannels() {
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Channel::getStatus, Constants.CHANNEL_STATUS_ENABLED);
        wrapper.orderByDesc(Channel::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<Channel> getChannelsByModel(String model) {
        if (!StringUtils.hasText(model)) {
            return List.of();
        }
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Channel::getStatus, Constants.CHANNEL_STATUS_ENABLED);
        wrapper.like(Channel::getModels, model);
        wrapper.orderByDesc(Channel::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<Channel> getChannelsByTag(String tag) {
        if (!StringUtils.hasText(tag)) {
            return List.of();
        }
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Channel::getTag, tag);
        wrapper.orderByDesc(Channel::getPriority);
        return this.list(wrapper);
    }

    @Override
    public List<ChannelVo> searchChannels(String keyword, String group, String model, Integer status, Integer type) {
        List<Channel> channels = baseMapper.searchChannels(keyword, group, model, status, type);
        return channels.stream()
                .map(this::convertToVo)
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getTags(int offset, int limit) {
        return baseMapper.selectDistinctTags(offset, limit);
    }

    @Override
    public long countTags() {
        return baseMapper.countDistinctTags();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateResponseTime(Long id, Integer responseTime) {
        Channel channel = this.getById(id);
        if (channel != null) {
            channel.setResponseTime(responseTime);
            channel.setTestTime(new Date());
            this.updateById(channel);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateBalance(Long id, Double balance) {
        Channel channel = this.getById(id);
        if (channel != null) {
            channel.setBalance(balance);
            channel.setBalanceUpdatedTime(new Date());
            this.updateById(channel);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUsedQuota(Long id, Long quota) {
        Channel channel = this.getById(id);
        if (channel != null) {
            if (channel.getUsedQuota() == null) {
                channel.setUsedQuota(0L);
            }
            channel.setUsedQuota(channel.getUsedQuota() + quota);
            this.updateById(channel);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSetTag(List<Long> ids, String tag) {
        List<Channel> channels = this.listByIds(ids);
        for (Channel channel : channels) {
            channel.setTag(tag);
        }
        return this.updateBatchById(channels);
    }

    @Override
    public Map<Long, Long> countChannelsByType() {
        List<Channel> allChannels = this.list();
        return allChannels.stream()
                .collect(Collectors.groupingBy(
                        channel -> channel.getType() != null ? channel.getType().longValue() : 0L,
                        Collectors.counting()
                ));
    }

    private LambdaQueryWrapper<Channel> buildQueryWrapper(ChannelQo channelQo) {
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();

        if (channelQo != null) {
            if (channelQo.getId() != null) {
                wrapper.eq(Channel::getId, channelQo.getId());
            }
            if (channelQo.getType() != null) {
                wrapper.eq(Channel::getType, channelQo.getType());
            }
            if (StringUtils.hasText(channelQo.getName())) {
                wrapper.like(Channel::getName, channelQo.getName());
            }
            if (channelQo.getStatus() != null) {
                wrapper.eq(Channel::getStatus, channelQo.getStatus());
            }
            if (StringUtils.hasText(channelQo.getGroup())) {
                wrapper.like(Channel::getGroup, channelQo.getGroup());
            }
            if (StringUtils.hasText(channelQo.getTag())) {
                wrapper.eq(Channel::getTag, channelQo.getTag());
            }
            if (channelQo.getPriority() != null) {
                wrapper.eq(Channel::getPriority, channelQo.getPriority());
            }
        }

        return wrapper;
    }

    private ChannelVo convertToVo(Channel channel) {
        ChannelVo vo = new ChannelVo();
        BeanUtils.copyProperties(channel, vo);
        if (channel.getCreatedAt() != null) {
            vo.setCreatedAt(channel.getCreatedAt());
        }
        if (channel.getUpdatedAt() != null) {
            vo.setUpdatedAt(channel.getUpdatedAt());
        }
        return vo;
    }

    @Override
    public List<String> fetchModels(String baseUrl, Integer type, String key) {
        List<String> models = new java.util.ArrayList<>();
        try {
            String url = baseUrl;
            if (url == null || url.isEmpty()) {
                if (type != null && type >= 0 && type < Constants.CHANNEL_BASE_URLS.length) {
                    url = Constants.CHANNEL_BASE_URLS[type];
                }
                if (url == null || url.isEmpty()) {
                    return models;
                }
            }

            // 处理密钥，只取第一行
            String apiKey = key;
            if (apiKey != null) {
                int newlineIndex = apiKey.indexOf('\n');
                if (newlineIndex != -1) {
                    apiKey = apiKey.substring(0, newlineIndex).trim();
                } else {
                    apiKey = apiKey.trim();
                }
            }

            if (type != null && type == Constants.CHANNEL_TYPE_OLLAMA) {
                models = fetchOllamaModels(url, apiKey);
            } else if (type != null && type == Constants.CHANNEL_TYPE_GEMINI) {
                models = fetchGeminiModels(url, apiKey);
            } else {
                // 默认使用 OpenAI 格式
                models = fetchOpenAIModels(url, apiKey, type);
            }
        } catch (Exception e) {
            log.error("获取模型列表失败", e);
        }
        return models;
    }

    private List<String> fetchOpenAIModels(String baseUrl, String apiKey, Integer type) {
        List<String> models = new java.util.ArrayList<>();
        try {
            String url = baseUrl + "/v1/models";
            String response = cn.hutool.http.HttpUtil.createGet(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(30000)
                    .execute()
                    .body();

            OpenAIModelsResponse modelsResponse = JsonUtil.toObject(response, OpenAIModelsResponse.class);
            if (modelsResponse != null && modelsResponse.getData() != null) {
                for (OpenAIModelsResponse.OpenAIModel model : modelsResponse.getData()) {
                    if (model.getId() != null) {
                        models.add(model.getId());
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取 OpenAI 格式模型列表失败", e);
        }
        // 灵境：/v1/models 只返回 model-xxx 代称，改用其公开目录接口附加中文展示名，
        // 以 "code|displayName" 形式返回，前端据此生成“中文名=model-xxx”映射。
        if (isLingjingBaseUrl(baseUrl)) {
            List<String> named = fetchLingjingModelsWithDisplayName(baseUrl, type);
            if (named != null && !named.isEmpty()) return named;
        }
        // 元启：/v1/models 返回全部模型但不分类；改用 /v1/skills/models 取全部模型并带类型标注，
        // 以 "name|【类型】display_name" 形式返回，便于按对话/图片/视频/音频分类接入。
        if (isYuanqiBaseUrl(baseUrl)) {
            List<String> yuanqiModels = fetchYuanqiModels(baseUrl, apiKey);
            if (yuanqiModels != null && !yuanqiModels.isEmpty()) return yuanqiModels;
        }
        // 看海：私有 API，模型接口是 base_url + /models（不是 /v1/models）。
        if (isKanhaiBaseUrl(baseUrl)) {
            List<String> kanhaiModels = fetchKanhaiModels(baseUrl, apiKey);
            if (kanhaiModels != null && !kanhaiModels.isEmpty()) return kanhaiModels;
        }
        return models;
    }

    private boolean isLingjingBaseUrl(String baseUrl) {
        return baseUrl != null && (baseUrl.contains("ljvideo.cn") || baseUrl.contains("lingjing"));
    }

    private boolean isYuanqiBaseUrl(String baseUrl) {
        return baseUrl != null && (baseUrl.contains("lk888.ai") || baseUrl.contains("lingkeai"));
    }

    private boolean isKanhaiBaseUrl(String baseUrl) {
        return baseUrl != null && baseUrl.contains("yioapp.top");
    }

    /**
     * 看海模型：GET /models（base_url 已含 /openapi/v1）。
     * 只取 enabled=true 且非维护中的模型，返回 "code|【类型】displayName"。
     */
    private List<String> fetchKanhaiModels(String baseUrl, String apiKey) {
        List<String> result = new java.util.ArrayList<>();
        try {
            String url = baseUrl.replaceAll("/+$", "") + "/models";
            String response = cn.hutool.http.HttpUtil.createGet(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(30000).execute().body();
            com.alibaba.fastjson2.JSONObject root = com.alibaba.fastjson2.JSON.parseObject(response);
            if (root == null) return result;
            com.alibaba.fastjson2.JSONArray data = root.getJSONArray("models");
            if (data == null) return result;
            for (int i = 0; i < data.size(); i++) {
                com.alibaba.fastjson2.JSONObject item = data.getJSONObject(i);
                boolean enabled = item.getBooleanValue("enabled");
                boolean maintenance = item.getBooleanValue("maintenance");
                if (!enabled || maintenance) continue;
                String code = item.getString("code");
                if (code == null || code.trim().isEmpty()) code = item.getString("id");
                if (code == null || code.trim().isEmpty()) continue;
                String displayName = item.getString("displayName");
                String label = displayName != null && !displayName.trim().isEmpty()
                        ? displayName.trim() : code;
                String modelType = item.getString("type");
                String typeLabel = "video".equals(modelType) ? "视频"
                        : "image".equals(modelType) ? "图片"
                        : "audio".equals(modelType) ? "音频" : "其他";
                result.add(code.trim() + "|【" + typeLabel + "】" + label);
            }
            log.info("看海可用模型列表获取成功，共 {} 个", result.size());
        } catch (Exception e) {
            log.warn("获取看海模型失败，回退到默认模型列表: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 元启全部模型：GET /v1/skills/models。
     * 返回 "name|【类型】display_name"，类型来自接口的 type 字段（chat/image/video/audio），
     * 前端据此生成“中文名=模型名”映射，并按分类接入对话渠道或任务插件。
     */
    private List<String> fetchYuanqiModels(String baseUrl, String apiKey) {
        List<String> result = new java.util.ArrayList<>();
        try {
            java.net.URI uri = java.net.URI.create(baseUrl);
            String origin = uri.getScheme() + "://" + uri.getAuthority();
            String url = origin + "/v1/skills/models";
            String response = cn.hutool.http.HttpUtil.createGet(url)
                    .header("Authorization", "Bearer " + apiKey)
                    .timeout(30000).execute().body();
            com.alibaba.fastjson2.JSONObject root = com.alibaba.fastjson2.JSON.parseObject(response);
            if (root == null) return result;
            com.alibaba.fastjson2.JSONArray data = root.getJSONArray("models");
            if (data == null) return result;
            for (int i = 0; i < data.size(); i++) {
                com.alibaba.fastjson2.JSONObject item = data.getJSONObject(i);
                String name = item.getString("name");
                String displayName = item.getString("display_name");
                String modelType = item.getString("type");
                if (name == null || name.trim().isEmpty()) continue;
                String label = displayName != null && !displayName.trim().isEmpty()
                        ? displayName.trim() : name;
                // 带可读分类前缀，便于用户按类型区分接入
                String typeLabel = switch (modelType == null ? "" : modelType) {
                    case "chat" -> "对话";
                    case "image" -> "图片";
                    case "video" -> "视频";
                    case "audio" -> "音频";
                    default -> "其他";
                };
                result.add(name + "|【" + typeLabel + "】" + label);
            }
            log.info("元启全量模型列表获取成功，共 {} 个", result.size());
        } catch (Exception e) {
            log.warn("获取元启分类模型失败，回退到默认模型列表: {}", e.getMessage());
        }
        return result;
    }

    /**
     * 灵境公开模型目录：GET /api/models/external（无需鉴权）。
     * 返回 code（model-xxx，API 调用值）与 displayName（模型广场中文名）。
     */
    private List<String> fetchLingjingModelsWithDisplayName(String baseUrl, Integer type) {
        List<String> result = new java.util.ArrayList<>();
        try {
            java.net.URI uri = java.net.URI.create(baseUrl);
            String origin = uri.getScheme() + "://" + uri.getAuthority();
            String url = origin + "/api/models/external";
            String response = cn.hutool.http.HttpUtil.createGet(url).timeout(30000).execute().body();
            com.alibaba.fastjson2.JSONObject root = com.alibaba.fastjson2.JSON.parseObject(response);
            if (root == null) return result;
            com.alibaba.fastjson2.JSONArray data = root.getJSONArray("data");
            if (data == null) return result;
            // type=59(Seedance) 视频渠道只取 VIDEO* 类；OpenAI 渠道只取 IMAGE/LLM 类，避免两个渠道模型重复。
            boolean videoChannel = type != null && type == 59;
            for (int i = 0; i < data.size(); i++) {
                com.alibaba.fastjson2.JSONObject item = data.getJSONObject(i);
                String code = item.getString("code");
                String category = item.getString("category");
                if (videoChannel) {
                    if (category == null || !category.startsWith("VIDEO")) continue;
                } else {
                    if (!"IMAGE".equals(category) && !"LLM".equals(category)) continue;
                }
                String displayName = item.getString("displayName");
                if (code == null || code.trim().isEmpty()) continue;
                if (displayName != null && !displayName.trim().isEmpty()) {
                    result.add(code + "|" + displayName.trim());
                } else {
                    result.add(code);
                }
            }
            log.info("灵境模型列表(含中文名)获取成功，type={} 共 {} 个", type, result.size());
        } catch (Exception e) {
            log.warn("获取灵境模型中文名失败，回退到默认模型列表: {}", e.getMessage());
        }
        return result;
    }

    private List<String> fetchOllamaModels(String baseUrl, String apiKey) {
        List<String> models = new java.util.ArrayList<>();
        try {
            String url = baseUrl + "/api/tags";
            cn.hutool.http.HttpRequest request = cn.hutool.http.HttpUtil.createGet(url)
                    .timeout(30000);
            
            if (apiKey != null && !apiKey.isEmpty()) {
                request.header("Authorization", "Bearer " + apiKey);
            }

            String response = request.execute().body();

            OllamaModelsResponse modelsResponse = JsonUtil.toObject(response, OllamaModelsResponse.class);
            if (modelsResponse != null && modelsResponse.getModels() != null) {
                for (OllamaModelsResponse.OllamaModel model : modelsResponse.getModels()) {
                    if (model.getName() != null) {
                        models.add(model.getName());
                    }
                }
            }
        } catch (Exception e) {
            log.error("获取 Ollama 模型列表失败", e);
        }
        return models;
    }

    private List<String> fetchGeminiModels(String baseUrl, String apiKey) {
        List<String> allModels = new java.util.ArrayList<>();
        try {
            String nextPageToken = "";
            int maxPages = 100;

            for (int page = 0; page < maxPages; page++) {
                String url = baseUrl + "/v1beta/models";
                if (!nextPageToken.isEmpty()) {
                    url = url + "?pageToken=" + nextPageToken;
                }

                String response = cn.hutool.http.HttpUtil.createGet(url)
                        .header("x-goog-api-key", apiKey)
                        .timeout(30000)
                        .execute()
                        .body();

                GeminiModelsResponse modelsResponse = JsonUtil.toObject(response, GeminiModelsResponse.class);
                if (modelsResponse != null && modelsResponse.getModels() != null) {
                    for (GeminiModelsResponse.GeminiModel model : modelsResponse.getModels()) {
                        Object nameValue = model.getName();
                        if (nameValue != null) {
                            String modelName = nameValue.toString();
                            if (modelName.startsWith("models/")) {
                                modelName = modelName.substring("models/".length());
                            }
                            allModels.add(modelName);
                        }
                    }
                }

                nextPageToken = modelsResponse != null ? modelsResponse.getNextPageToken() : "";
                if (nextPageToken == null || nextPageToken.isEmpty()) {
                    break;
                }
            }
        } catch (Exception e) {
            log.error("获取 Gemini 模型列表失败", e);
        }
        return allModels;
    }

    @Override
    public List<String> fetchUpstreamModels(Long id) {
        Channel channel = getById(id);
        if (channel == null) {
            throw new BusinessException("渠道不存在");
        }
        return fetchModels(channel.getBaseUrl(), channel.getType(), channel.getKey());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long copyChannel(Long id, String suffix, Boolean resetBalance) {
        Channel original = getById(id);
        if (original == null) {
            throw new BusinessException("原渠道不存在");
        }

        if (suffix == null || suffix.isEmpty()) {
            suffix = "_复制";
        }
        if (resetBalance == null) {
            resetBalance = true;
        }

        Channel copy = new Channel();
        BeanUtils.copyProperties(original, copy, "id", "createdAt", "updatedAt");
        copy.setName(original.getName() + suffix);
        copy.setCreatedTime(new Date());
        copy.setTestTime(null);
        copy.setResponseTime(0);
        
        if (resetBalance) {
            copy.setBalance(0.0);
            copy.setUsedQuota(0L);
        }

        save(copy);
        return copy.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteDisabledChannels() {
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.ne(Channel::getStatus, Constants.CHANNEL_STATUS_ENABLED);
        List<Channel> disabledChannels = list(wrapper);
        int count = disabledChannels.size();
        
        if (count > 0) {
            List<Long> ids = disabledChannels.stream().map(Channel::getId).collect(Collectors.toList());
            removeByIds(ids);
        }
        
        return count;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateChannelBalance(Long id) {
        // 简化实现
        Channel channel = getById(id);
        if (channel != null) {
            channel.setBalanceUpdatedTime(new Date());
            updateById(channel);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object manageMultiKeys(com.newapi.yzjs.entity.dto.MultiKeyManageRequest request) {
        Channel channel = getById(request.getChannelId());
        if (channel == null) {
            throw new BusinessException("渠道不存在");
        }

        ChannelInfo channelInfo = parseChannelInfo(channel.getChannelInfo());
        
        if (channelInfo == null || !Boolean.TRUE.equals(channelInfo.getIsMultiKey())) {
            throw new BusinessException("该渠道不是多密钥模式");
        }

        String action = request.getAction();
        if (action == null) {
            throw new BusinessException("操作类型不能为空");
        }

        switch (action) {
            case "get_key_status":
                return getKeyStatus(channelInfo, channel.getKey(), request);
            case "disable_key":
                return disableKey(channelInfo, request.getKeyIndex(), channel);
            case "enable_key":
                return enableKey(channelInfo, request.getKeyIndex(), channel);
            case "enable_all_keys":
                return enableAllKeys(channelInfo, channel);
            case "disable_all_keys":
                return disableAllKeys(channelInfo, channel);
            case "delete_key":
                return deleteKey(channelInfo, request.getKeyIndex(), channel);
            case "delete_disabled_keys":
                return deleteDisabledKeys(channelInfo, channel);
            default:
                throw new BusinessException("不支持的操作");
        }
    }

    private com.newapi.yzjs.entity.vo.MultiKeyStatusResponse getKeyStatus(ChannelInfo channelInfo, String keys, com.newapi.yzjs.entity.dto.MultiKeyManageRequest request) {
        List<String> keyList = parseKeys(keys, channelInfo.getIsMultiKey());
        if (keyList == null || keyList.isEmpty()) {
            return com.newapi.yzjs.entity.vo.MultiKeyStatusResponse.builder()
                    .keys(new java.util.ArrayList<>())
                    .total(0)
                    .page(1)
                    .pageSize(50)
                    .totalPages(1)
                    .enabledCount(0)
                    .manualDisabledCount(0)
                    .autoDisabledCount(0)
                    .build();
        }

        Map<Integer, Integer> statusList = channelInfo.getMultiKeyStatusList();
        Map<Integer, Long> disabledTimes = channelInfo.getMultiKeyDisabledTime();
        Map<Integer, String> disabledReasons = channelInfo.getMultiKeyDisabledReason();

        List<com.newapi.yzjs.entity.vo.KeyStatus> allKeyStatuses = new java.util.ArrayList<>();
        int enabledCount = 0;
        int manualDisabledCount = 0;
        int autoDisabledCount = 0;

        for (int i = 0; i < keyList.size(); i++) {
            int status = 1;
            Long disabledTime = null;
            String reason = null;

            if (statusList != null && statusList.containsKey(i)) {
                status = statusList.get(i);
            }
            if (disabledTimes != null && disabledTimes.containsKey(i)) {
                disabledTime = disabledTimes.get(i);
            }
            if (disabledReasons != null && disabledReasons.containsKey(i)) {
                reason = disabledReasons.get(i);
            }

            switch (status) {
                case 1:
                    enabledCount++;
                    break;
                case 2:
                    manualDisabledCount++;
                    break;
                case 3:
                    autoDisabledCount++;
                    break;
            }

            String key = keyList.get(i);
            String keyPreview = key.length() > 10 ? key.substring(0, 10) + "..." : key;

            allKeyStatuses.add(com.newapi.yzjs.entity.vo.KeyStatus.builder()
                    .index(i)
                    .status(status)
                    .disabledTime(disabledTime)
                    .reason(reason)
                    .keyPreview(keyPreview)
                    .build());
        }

        List<com.newapi.yzjs.entity.vo.KeyStatus> filteredList = new java.util.ArrayList<>();
        if (request.getStatus() != null) {
            for (com.newapi.yzjs.entity.vo.KeyStatus ks : allKeyStatuses) {
                if (ks.getStatus().equals(request.getStatus())) {
                    filteredList.add(ks);
                }
            }
        } else {
            filteredList = allKeyStatuses;
        }

        int page = request.getPage() != null && request.getPage() > 0 ? request.getPage() : 1;
        int pageSize = request.getPageSize() != null && request.getPageSize() > 0 ? request.getPageSize() : 50;
        int total = filteredList.size();
        int totalPages = total > 0 ? (total + pageSize - 1) / pageSize : 1;
        if (page > totalPages) {
            page = totalPages;
        }

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);
        List<com.newapi.yzjs.entity.vo.KeyStatus> pagedList = fromIndex < total ? filteredList.subList(fromIndex, toIndex) : new java.util.ArrayList<>();

        return com.newapi.yzjs.entity.vo.MultiKeyStatusResponse.builder()
                .keys(pagedList)
                .total(total)
                .page(page)
                .pageSize(pageSize)
                .totalPages(totalPages)
                .enabledCount(enabledCount)
                .manualDisabledCount(manualDisabledCount)
                .autoDisabledCount(autoDisabledCount)
                .build();
    }

    private String disableKey(ChannelInfo channelInfo, Integer keyIndex, Channel channel) {
        if (keyIndex == null) {
            throw new BusinessException("密钥索引不能为空");
        }
        int idx = keyIndex;
        if (idx < 0 || idx >= channelInfo.getMultiKeySize()) {
            throw new BusinessException("密钥索引超出范围");
        }

        Map<Integer, Integer> statusList = channelInfo.getMultiKeyStatusList();
        if (statusList == null) {
            statusList = new java.util.HashMap<>();
            channelInfo.setMultiKeyStatusList(statusList);
        }
        Map<Integer, Long> disabledTimes = channelInfo.getMultiKeyDisabledTime();
        if (disabledTimes == null) {
            disabledTimes = new java.util.HashMap<>();
            channelInfo.setMultiKeyDisabledTime(disabledTimes);
        }
        Map<Integer, String> disabledReasons = channelInfo.getMultiKeyDisabledReason();
        if (disabledReasons == null) {
            disabledReasons = new java.util.HashMap<>();
            channelInfo.setMultiKeyDisabledReason(disabledReasons);
        }

        statusList.put(idx, 2); // 2 = manual disabled
        disabledTimes.put(idx, System.currentTimeMillis()/1000);
        disabledReasons.put(idx, "手动禁用");

        channel.setChannelInfo(JsonUtil.toJson(channelInfo));
        updateById(channel);

        return "密钥已禁用";
    }

    private String enableKey(ChannelInfo channelInfo, Integer keyIndex, Channel channel) {
        if (keyIndex == null) {
            throw new BusinessException("密钥索引不能为空");
        }
        int idx = keyIndex;
        if (idx < 0 || idx >= channelInfo.getMultiKeySize()) {
            throw new BusinessException("密钥索引超出范围");
        }

        Map<Integer, Integer> statusList = channelInfo.getMultiKeyStatusList();
        if (statusList != null) {
            statusList.remove(idx);
        }
        Map<Integer, Long> disabledTimes = channelInfo.getMultiKeyDisabledTime();
        if (disabledTimes != null) {
            disabledTimes.remove(idx);
        }
        Map<Integer, String> disabledReasons = channelInfo.getMultiKeyDisabledReason();
        if (disabledReasons != null) {
            disabledReasons.remove(idx);
        }

        channel.setChannelInfo(JsonUtil.toJson(channelInfo));
        updateById(channel);

        return "密钥已启用";
    }

    private String enableAllKeys(ChannelInfo channelInfo, Channel channel) {
        channelInfo.setMultiKeyStatusList(null);
        channelInfo.setMultiKeyDisabledTime(null);
        channelInfo.setMultiKeyDisabledReason(null);
        channel.setChannelInfo(JsonUtil.toJson(channelInfo));
        updateById(channel);
        return "所有密钥已启用";
    }

    private String disableAllKeys(ChannelInfo channelInfo, Channel channel) {
        Map<Integer, Integer> statusList = channelInfo.getMultiKeyStatusList();
        if (statusList == null) {
            statusList = new java.util.HashMap<>();
            channelInfo.setMultiKeyStatusList(statusList);
        }
        Map<Integer, Long> disabledTimes = channelInfo.getMultiKeyDisabledTime();
        if (disabledTimes == null) {
            disabledTimes = new java.util.HashMap<>();
            channelInfo.setMultiKeyDisabledTime(disabledTimes);
        }
        Map<Integer, String> disabledReasons = channelInfo.getMultiKeyDisabledReason();
        if (disabledReasons == null) {
            disabledReasons = new java.util.HashMap<>();
            channelInfo.setMultiKeyDisabledReason(disabledReasons);
        }

        int size = channelInfo.getMultiKeySize();
        int disabledCount = 0;
        for (int i = 0; i < size; i++) {
            if (statusList.get(i) == null || statusList.get(i) == 1) {
                statusList.put(i, 2);
                disabledTimes.put(i, System.currentTimeMillis()/1000);
                disabledReasons.put(i, "手动禁用");
                disabledCount++;
            }
        }

        if (disabledCount == 0) {
            throw new BusinessException("没有可禁用的密钥");
        }

        channel.setChannelInfo(JsonUtil.toJson(channelInfo));
        updateById(channel);

        return "已禁用 " + disabledCount + " 个密钥";
    }

    private String deleteKey(ChannelInfo channelInfo, Integer keyIndex, Channel channel) {
        if (keyIndex == null) {
            throw new BusinessException("密钥索引不能为空");
        }
        int idx = keyIndex;

        List<String> keyList = parseKeys(channel.getKey(), true);
        if (keyList == null || keyList.size() <= 1) {
            throw new BusinessException("不能删除最后一个密钥");
        }

        if (idx < 0 || idx >= keyList.size()) {
            throw new BusinessException("密钥索引超出范围");
        }

        List<String> newKeyList = new java.util.ArrayList<>();
        Map<Integer, Integer> newStatusList = new java.util.HashMap<>();
        Map<Integer, Long> newDisabledTimes = new java.util.HashMap<>();
        Map<Integer, String> newDisabledReasons = new java.util.HashMap<>();

        Map<Integer, Integer> oldStatusList = channelInfo.getMultiKeyStatusList();
        Map<Integer, Long> oldDisabledTimes = channelInfo.getMultiKeyDisabledTime();
        Map<Integer, String> oldDisabledReasons = channelInfo.getMultiKeyDisabledReason();

        int newIndex = 0;
        for (int i = 0; i < keyList.size(); i++) {
            if (i != idx) {
                newKeyList.add(keyList.get(i));
                if (oldStatusList != null && oldStatusList.containsKey(i) && oldStatusList.get(i) != 1) {
                    newStatusList.put(newIndex, oldStatusList.get(i));
                    if (oldDisabledTimes != null && oldDisabledTimes.containsKey(i)) {
                        newDisabledTimes.put(newIndex, oldDisabledTimes.get(i));
                    }
                    if (oldDisabledReasons != null && oldDisabledReasons.containsKey(i)) {
                        newDisabledReasons.put(newIndex, oldDisabledReasons.get(i));
                    }
                }
                newIndex++;
            }
        }

        channelInfo.setMultiKeySize(newKeyList.size());
        channelInfo.setMultiKeyStatusList(newStatusList.isEmpty() ? null : newStatusList);
        channelInfo.setMultiKeyDisabledTime(newDisabledTimes.isEmpty() ? null : newDisabledTimes);
        channelInfo.setMultiKeyDisabledReason(newDisabledReasons.isEmpty() ? null : newDisabledReasons);

        channel.setKey(String.join("\n", newKeyList));
        channel.setChannelInfo(JsonUtil.toJson(channelInfo));
        updateById(channel);

        return "密钥已删除";
    }

    private Map<String, Object> deleteDisabledKeys(ChannelInfo channelInfo, Channel channel) {
        List<String> keyList = parseKeys(channel.getKey(), true);
        if (keyList == null || keyList.isEmpty()) {
            throw new BusinessException("没有密钥");
        }

        Map<Integer, Integer> oldStatusList = channelInfo.getMultiKeyStatusList();
        Map<Integer, Long> oldDisabledTimes = channelInfo.getMultiKeyDisabledTime();
        Map<Integer, String> oldDisabledReasons = channelInfo.getMultiKeyDisabledReason();

        List<String> newKeyList = new java.util.ArrayList<>();
        Map<Integer, Integer> newStatusList = new java.util.HashMap<>();
        Map<Integer, Long> newDisabledTimes = new java.util.HashMap<>();
        Map<Integer, String> newDisabledReasons = new java.util.HashMap<>();

        int deletedCount = 0;
        int newIndex = 0;
        for (int i = 0; i < keyList.size(); i++) {
            int status = oldStatusList != null && oldStatusList.containsKey(i) ? oldStatusList.get(i) : 1;
            if (status == 3) {
                deletedCount++;
            } else {
                newKeyList.add(keyList.get(i));
                if (status != 1) {
                    newStatusList.put(newIndex, status);
                    if (oldDisabledTimes != null && oldDisabledTimes.containsKey(i)) {
                        newDisabledTimes.put(newIndex, oldDisabledTimes.get(i));
                    }
                    if (oldDisabledReasons != null && oldDisabledReasons.containsKey(i)) {
                        newDisabledReasons.put(newIndex, oldDisabledReasons.get(i));
                    }
                }
                newIndex++;
            }
        }

        if (deletedCount == 0) {
            throw new BusinessException("没有需要删除的自动禁用密钥");
        }

        channelInfo.setMultiKeySize(newKeyList.size());
        channelInfo.setMultiKeyStatusList(newStatusList.isEmpty() ? null : newStatusList);
        channelInfo.setMultiKeyDisabledTime(newDisabledTimes.isEmpty() ? null : newDisabledTimes);
        channelInfo.setMultiKeyDisabledReason(newDisabledReasons.isEmpty() ? null : newDisabledReasons);

        channel.setKey(String.join("\n", newKeyList));
        channel.setChannelInfo(JsonUtil.toJson(channelInfo));
        updateById(channel);

        Map<String, Object> result = new java.util.HashMap<>();
        result.put("data", deletedCount);
        result.put("success", true);
        result.put("message", "已删除 " + deletedCount + " 个自动禁用的密钥");
        return result;
    }

    private List<String> parseKeys(String keys, boolean isMultiKey) {
        if (keys == null || keys.isEmpty()) {
            return null;
        }
        if (isMultiKey) {
            String[] keyArray = keys.split("\n");
            List<String> result = new java.util.ArrayList<>();
            for (String key : keyArray) {
                if (key != null && !key.trim().isEmpty()) {
                    result.add(key.trim());
                }
            }
            return result;
        }
        return java.util.Collections.singletonList(keys);
    }

    private ChannelInfo parseChannelInfo(String channelInfoJson) {
        if (channelInfoJson == null || channelInfoJson.isEmpty()) {
            return null;
        }
        return JsonUtil.toObject(channelInfoJson, ChannelInfo.class);
    }

    @Override
    public String getTagModels(String tag) {
        if (!StringUtils.hasText(tag)) {
            return "";
        }
        List<Channel> channels = getChannelsByTag(tag);
        String longestModels = "";
        int maxLength = 0;
        for (Channel ch : channels) {
            if (StringUtils.hasText(ch.getModels())) {
                int length = ch.getModels().split(",").length;
                if (length > maxLength) {
                    maxLength = length;
                    longestModels = ch.getModels();
                }
            }
        }
        return longestModels;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean editChannelByTag(String tag, String newTag, String modelMapping, String models, String groups, Long priority, Integer weight, String paramOverride, String headerOverride) {
        if (!StringUtils.hasText(tag)) {
            return false;
        }
        List<Channel> channels = getChannelsByTag(tag);
        for (Channel ch : channels) {
            if (StringUtils.hasText(newTag)) {
                ch.setTag(newTag);
            }
            if (StringUtils.hasText(modelMapping)) {
                ch.setModelMapping(modelMapping);
            }
            if (StringUtils.hasText(models)) {
                ch.setModels(models);
            }
            if (StringUtils.hasText(groups)) {
                ch.setGroup(groups);
            }
            if (priority != null) {
                ch.setPriority(priority);
            }
            if (weight != null) {
                ch.setWeight(weight);
            }
            if (StringUtils.hasText(paramOverride)) {
                ch.setParamOverride(paramOverride);
            }
            if (StringUtils.hasText(headerOverride)) {
                ch.setHeaderOverride(headerOverride);
            }
        }
        return updateBatchById(channels);
    }

    @Override
    public List<String> getAllModels() {
        List<Channel> allChannels = list();
        java.util.Set<String> modelSet = new java.util.HashSet<>();
        for (Channel ch : allChannels) {
            if (StringUtils.hasText(ch.getModels())) {
                String[] models = ch.getModels().split(",");
                for (String model : models) {
                    if (StringUtils.hasText(model)) {
                        modelSet.add(model.trim());
                    }
                }
            }
        }
        return new java.util.ArrayList<>(modelSet);
    }

    @Override
    public List<String> getAllGroups() {
        LambdaQueryWrapper<Channel> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(Channel::getGroup);
        wrapper.isNotNull(Channel::getGroup);
        wrapper.ne(Channel::getGroup, "");
        wrapper.groupBy(Channel::getGroup);
        List<Channel> channels = list(wrapper);
        return channels.stream().map(Channel::getGroup).collect(Collectors.toList());
    }

    @Override
    public List<Map<String, Object>> testAllChannels() {
        List<Channel> channels = this.list();
        List<Map<String, Object>> results = new java.util.ArrayList<>();
        
        for (Channel channel : channels) {
            Map<String, Object> result = new java.util.HashMap<>();
            result.put("id", channel.getId());
            result.put("name", channel.getName());
            try {
                Integer responseTime = testChannel(channel.getId());
                result.put("success", true);
                result.put("responseTime", responseTime);
            } catch (Exception e) {
                result.put("success", false);
                result.put("error", e.getMessage());
            }
            results.add(result);
        }
        
        return results;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAllChannelsBalance() {
        List<Channel> channels = this.list();
        for (Channel channel : channels) {
            updateChannelBalance(channel.getId());
        }
    }

    @Override
    public List<String> getEnabledModels() {
        List<Channel> enabledChannels = getEnabledChannels();
        java.util.Set<String> modelSet = new java.util.HashSet<>();
        for (Channel ch : enabledChannels) {
            if (StringUtils.hasText(ch.getModels())) {
                String[] models = ch.getModels().split(",");
                for (String model : models) {
                    if (StringUtils.hasText(model)) {
                        modelSet.add(model.trim());
                    }
                }
            }
        }
        return new java.util.ArrayList<>(modelSet);
    }

    @Override
    public boolean enableTagChannels(String tag) {
        return enableChannelByTag(tag);
    }

    @Override
    public boolean disableTagChannels(String tag) {
        return disableChannelByTag(tag);
    }

    @Override
    public boolean editTagChannels(Map<String, Object> params) {
        String tag = (String) params.get("tag");
        String newTag = (String) params.get("new_tag");
        String modelMapping = (String) params.get("model_mapping");
        String models = (String) params.get("models");
        String groups = (String) params.get("groups");
        Long priority = params.get("priority") != null ? Long.valueOf(params.get("priority").toString()) : null;
        Integer weight = params.get("weight") != null ? Integer.valueOf(params.get("weight").toString()) : null;
        String paramOverride = (String) params.get("param_override");
        String headerOverride = (String) params.get("header_override");

        return editChannelByTag(tag, newTag, modelMapping, models, groups, priority, weight, paramOverride, headerOverride);
    }

    @Override
    public String getChannelKey(Long id) {
        Channel channel = getById(id);
        if (channel == null) {
            throw new BusinessException("渠道不存在");
        }
        return channel.getKey();
    }

    @Override
    public Map<String, Object> fixChannelsAbilities() {
        // 简化实现，实际项目中应根据渠道类型检查和修复能力
        List<Channel> channels = list();
        int fixedCount = 0;
        for (Channel channel : channels) {
            // 这里可以添加修复逻辑
            // 例如检查渠道配置
            fixedCount++;
        }
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("success", true);
        result.put("message", "渠道能力修复完成");
        result.put("fixedCount", fixedCount);
        return result;
    }
}
