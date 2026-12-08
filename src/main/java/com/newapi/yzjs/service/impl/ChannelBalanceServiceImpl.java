package com.newapi.yzjs.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.vo.BalanceUpdateResultVo;
import com.newapi.yzjs.mapper.ChannelMapper;
import com.newapi.yzjs.service.IChannelBalanceService;
import com.newapi.yzjs.util.SsrfGuard;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 渠道余额查询与自动禁用。
 * 调用上游 OpenAI 兼容的 /v1/dashboard/billing/credit_grants 与 /v1/dashboard/billing/usage 接口。
 */
@Slf4j
@Service
public class ChannelBalanceServiceImpl implements IChannelBalanceService {

    private final ChannelMapper channelMapper;
    private final SsrfGuard ssrfGuard;

    @Value("${price-source.timeout-seconds:10}")
    private int timeoutSeconds;

    public ChannelBalanceServiceImpl(ChannelMapper channelMapper, SsrfGuard ssrfGuard) {
        this.channelMapper = channelMapper;
        this.ssrfGuard = ssrfGuard;
    }

    @Override
    public BalanceUpdateResultVo updateBalance(Long channelId) {
        Channel channel = channelMapper.selectById(channelId);
        if (channel == null) {
            return BalanceUpdateResultVo.builder().channelId(channelId).success(false).error("渠道不存在").build();
        }
        if (!StringUtils.hasText(channel.getBaseUrl()) || !StringUtils.hasText(channel.getKey())) {
            return BalanceUpdateResultVo.builder().channelId(channelId).channelName(channel.getName())
                    .success(false).error("渠道缺少 base_url 或 key，无法查询余额").build();
        }
        try {
            ssrfGuard.validate(channel.getBaseUrl());
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(timeoutSeconds)).build();
            String base = channel.getBaseUrl().replaceAll("/+$", "");
            String auth = "Bearer " + channel.getKey();

            // 余额（credit_grants）
            double balance = 0;
            String creditJson = httpGet(client, base + "/v1/dashboard/billing/credit_grants", auth);
            JSONObject credit = JSON.parseObject(creditJson);
            if (credit != null) {
                Double total = credit.getDouble("total_available");
                if (total != null) balance = total;
                else {
                    com.alibaba.fastjson2.JSONArray grants = credit.getJSONArray("data");
                    if (grants != null) {
                        for (int i = 0; i < grants.size(); i++) {
                            JSONObject g = grants.getJSONObject(i);
                            Double used = g.getDouble("used");
                            Double totalGranted = g.getDouble("total_granted");
                            if (totalGranted != null) balance += totalGranted - (used == null ? 0 : used);
                        }
                    }
                }
            }

            // 已用额度（Quota）
            double usedQuota = 0;
            try {
                String usageJson = httpGet(client, base + "/v1/dashboard/billing/usage", auth);
                JSONObject usage = JSON.parseObject(usageJson);
                if (usage != null && usage.getDouble("total_usage") != null) {
                    usedQuota = usage.getDouble("total_usage") * 500000; // USD -> quota 粗略换算
                }
            } catch (Exception ignore) {
                log.debug("渠道 {} 已用额度查询失败，忽略", channelId);
            }

            channel.setBalance(balance);
            channel.setUsedQuota((long) usedQuota);
            channel.setBalanceUpdatedTime(new Date());
            channelMapper.updateById(channel);

            return BalanceUpdateResultVo.builder().channelId(channelId).channelName(channel.getName())
                    .success(true).balance(balance).usedQuota(usedQuota).build();
        } catch (Exception e) {
            log.warn("渠道 {} 余额查询失败: {}", channelId, e.getMessage());
            return BalanceUpdateResultVo.builder().channelId(channelId).channelName(channel.getName())
                    .success(false).error(e.getMessage()).build();
        }
    }

    @Override
    public List<BalanceUpdateResultVo> updateAllEnabled() {
        List<Channel> channels = channelMapper.selectList(new LambdaQueryWrapper<Channel>()
                .eq(Channel::getDeleted, 0)
                .eq(Channel::getStatus, 1));
        List<BalanceUpdateResultVo> results = new ArrayList<>();
        for (Channel c : channels) {
            results.add(updateBalance(c.getId()));
        }
        return results;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int autoDisableExhausted() {
        List<Channel> channels = channelMapper.selectList(new LambdaQueryWrapper<Channel>()
                .eq(Channel::getDeleted, 0)
                .eq(Channel::getStatus, 1)
                .eq(Channel::getAutoBan, 1)
                .le(Channel::getBalance, 0));
        int count = 0;
        for (Channel c : channels) {
            c.setStatus(0);
            // 禁用原因记录到 other 字段
            String other = c.getOther() == null ? "" : c.getOther();
            c.setOther((other.isEmpty() ? "" : other + "; ") + "余额不足自动禁用");
            channelMapper.updateById(c);
            count++;
            log.info("渠道 {} ({}) 余额不足，已自动禁用", c.getId(), c.getName());
        }
        return count;
    }

    private String httpGet(HttpClient client, String url, String auth) throws Exception {
        HttpRequest req = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Authorization", auth)
                .GET().build();
        HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());
        if (resp.statusCode() < 200 || resp.statusCode() >= 300)
            throw new RuntimeException("HTTP " + resp.statusCode());
        return resp.body();
    }
}
