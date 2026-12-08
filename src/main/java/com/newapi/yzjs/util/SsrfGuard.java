package com.newapi.yzjs.util;

import com.newapi.exception.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.net.InetAddress;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * 价格来源 URL 的 SSRF 防护：仅允许 http/https，拒绝内网保留地址与环回地址。
 * 本地开发可通过 price-source.allow-private-network=true 放行。
 */
@Component
public class SsrfGuard {

    @Value("${price-source.allow-private-network:false}")
    private boolean allowPrivateNetwork;

    public void validate(String url) {
        if (!StringUtils.hasText(url)) {
            throw new BusinessException("URL不能为空");
        }
        URI uri;
        try {
            uri = new URI(url);
        } catch (Exception e) {
            throw new BusinessException("URL格式无效");
        }
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
            throw new BusinessException("仅允许 http/https 协议");
        }
        String host = uri.getHost();
        if (!StringUtils.hasText(host)) {
            throw new BusinessException("URL缺少主机名");
        }
        if (allowPrivateNetwork) return;
        String lower = host.toLowerCase(Locale.ROOT);
        if (lower.equals("localhost") || lower.endsWith(".localhost")) {
            throw new BusinessException("禁止访问本地地址");
        }
        try {
            for (InetAddress addr : InetAddress.getAllByName(host)) {
                if (addr.isLoopbackAddress() || addr.isSiteLocalAddress()
                        || addr.isLinkLocalAddress() || addr.isAnyLocalAddress()) {
                    throw new BusinessException("禁止访问内网地址");
                }
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("无法解析主机名");
        }
    }
}
