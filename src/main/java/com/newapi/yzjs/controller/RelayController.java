
package com.newapi.yzjs.controller;

import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.dto.TextQuotaSummary;
import com.newapi.yzjs.dto.openai.GeneralOpenAIRequest;
import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.Pricing;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.OpenAIModelsResponse;

import com.newapi.yzjs.relay.channel.AdaptorFactory;
import com.newapi.yzjs.relay.channel.ChannelAdaptor;
import com.newapi.yzjs.relay.channel.ChannelSelector;
import com.newapi.yzjs.relay.common.RelayInfo;
import com.newapi.yzjs.relay.constant.ApiType;
import com.newapi.yzjs.relay.constant.RelayMode;
import com.newapi.yzjs.service.IBillingService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.service.LogInfoGenerator;
import com.newapi.util.JsonUtil;
import com.newapi.util.TokenUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping
@RequiredArgsConstructor
public class RelayController {

    private final ChannelSelector channelSelector;
    private final IUserService userService;
    private final IBillingService billingService;
    private final ILogService logService;
    private final LogInfoGenerator logInfoGenerator;

    @GetMapping("/v1/models")
    public void listModels(HttpServletRequest request, HttpServletResponse response) {
        try {
            response.setStatus(HttpStatus.OK.value());
            response.setContentType("application/json; charset=UTF-8");
            response.getWriter().write(JsonUtil.toJson(OpenAIModelsResponse.createSampleResponse()));
        } catch (Exception e) {
            log.error("Failed to list models", e);
            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to list models");
        }
    }

    @GetMapping("/v1/models/{model}")
    public void retrieveModel(HttpServletRequest request, HttpServletResponse response, @PathVariable String model) {
        try {
            response.setStatus(HttpStatus.OK.value());
            response.setContentType("application/json; charset=UTF-8");
            OpenAIModelsResponse.OpenAIModel modelResponse = OpenAIModelsResponse.OpenAIModel.builder()
                    .id(model)
                    .object("model")
                    .created(1626777600L)
                    .ownedBy("new-api")
                    .build();
            response.getWriter().write(JsonUtil.toJson(modelResponse));
        } catch (Exception e) {
            log.error("Failed to retrieve model", e);
            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to retrieve model");
        }
    }

    @PostMapping("/v1/chat/completions")
    public void relayChatCompletions(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.CHAT_COMPLETIONS);
    }

    @PostMapping("/v1/completions")
    public void relayCompletions(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.COMPLETIONS);
    }

    @PostMapping("/v1/embeddings")
    public void relayEmbeddings(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.EMBEDDINGS);
    }

    @PostMapping("/v1/images/generations")
    public void relayImagesGenerations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.IMAGES_GENERATIONS);
    }

    @PostMapping("/v1/audio/transcriptions")
    public void relayAudioTranscriptions(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.AUDIO_TRANSCRIPTIONS);
    }

    @PostMapping("/v1/messages")
    public void relayClaudeMessages(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.CLAUDE_MESSAGES);
    }

    protected void handleRelay(HttpServletRequest request, HttpServletResponse response, RelayMode relayMode) {
        long startTime = System.currentTimeMillis();
        String requestId = TokenUtils.generateRequestId();
        Log logRecord = new Log();
        logRecord.setRequestId(requestId);
        logRecord.setType(Constants.LOG_TYPE_CONSUME);
        logRecord.setCreatedAt(System.currentTimeMillis() / 1000);

        BigDecimal preConsumedQuota = BigDecimal.ZERO;
        Usage estimatedUsage = new Usage();
        estimatedUsage.setPromptTokens(100);
        estimatedUsage.setCompletionTokens(50);
        estimatedUsage.setTotalTokens(150);

        try {
            Long userId = (Long) request.getAttribute("user_id");
            Long tokenId = (Long) request.getAttribute("token_id");
            String tokenName = (String) request.getAttribute("token_name");
            String tokenGroup = (String) request.getAttribute("token_group");
            String clientIp = TokenUtils.getClientIP(request);

            if (userId == null) {
                sendError(response, HttpStatus.UNAUTHORIZED, "未授权");
                return;
            }

            logRecord.setUserId(userId.intValue());
            logRecord.setTokenId(tokenId);
            logRecord.setTokenName(tokenName);
            logRecord.setGroup(tokenGroup);
            logRecord.setIp(clientIp);
            request.setCharacterEncoding("UTF-8");
            String requestBody = request.getReader().lines().reduce("", (accumulator, actual) -> accumulator + actual);
            GeneralOpenAIRequest openAIRequest = null;
            String modelName = null;
            boolean isStream = false;

            try {
                openAIRequest = JsonUtil.toObject(requestBody, GeneralOpenAIRequest.class);
                if (openAIRequest != null) {
                    modelName = openAIRequest.getModel();
                    isStream = openAIRequest.isStream();
                }
            } catch (Exception e) {
                log.warn("[{}] Failed to parse request body: {}", requestId, e.getMessage());
            }

            logRecord.setModelName(modelName);
            logRecord.setIsStream(isStream);

            Channel channel = channelSelector.selectChannel(modelName, tokenGroup);
            if (channel == null) {
                sendError(response, HttpStatus.NOT_FOUND, "没有找到适合模型的渠道: " + modelName);
                return;
            }

            logRecord.setChannelId(channel.getId());
            logRecord.setChannelName(channel.getName());

            String upstreamModelName = channelSelector.getUpstreamModelName(channel, modelName);

            RelayInfo info = new RelayInfo();
            info.setApiType(ApiType.fromCode(channel.getType() != null ? channel.getType() : 1));
            info.setRelayMode(relayMode);
            info.setChannel(channel);
            info.setModelName(modelName);
            info.setUpstreamModelName(upstreamModelName);
            info.setRequestId(requestId);
            info.setRequestUrl(request.getRequestURL().toString());
            info.setRequestPath(request.getRequestURI());
            info.setRequestHeaders(extractHeaders(request));
            info.setRequestBody(requestBody);
            info.setStream(isStream);

            log.info("[{}] Relay request: {} {} -> Channel: {}, Model: {}", 
                requestId, request.getMethod(), request.getRequestURI(), 
                channel.getName(), modelName);

            User user = userService.getById(userId);
            Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");

            // 获取定价信息
            Pricing pricing = billingService.getPricing(modelName);
            
            // 计算预扣费配额
            TextQuotaSummary estimatedSummary = billingService.calculateTextQuotaSummary(pricing, estimatedUsage, BigDecimal.ONE);
            preConsumedQuota = estimatedSummary.getQuota();

            // 预扣费
            if (!Boolean.TRUE.equals(unlimitedQuota)) {
                if (!billingService.checkUserAndTokenQuota(userId, tokenId, preConsumedQuota)) {
                    sendError(response, HttpStatus.PAYMENT_REQUIRED, "账户配额不足");
                    logRecord.setQuota(BigDecimal.valueOf(-1));
                    logRecord.setContent("账户配额不足");
                    logService.save(logRecord);
                    return;
                }
                preConsumedQuota = billingService.preConsume(userId, tokenId, preConsumedQuota, null);
            }

            ChannelAdaptor adaptor = AdaptorFactory.getAdaptor(channel);
            adaptor.init(info);

            Object convertedRequest = adaptor.convertOpenAIRequest(request, info, openAIRequest != null ? openAIRequest : requestBody);
            Object upstreamResponse = adaptor.doRequest(request, response, info, convertedRequest);

            if (upstreamResponse != null) {
                adaptor.doResponse(request, response, info, upstreamResponse);
            }

            long useTime = (System.currentTimeMillis() - startTime) / 1000;
            logRecord.setUseTime((int) useTime);

            // 获取实际 usage 信息
            Usage actualUsage = info.getUsage();
            if (actualUsage == null) {
                actualUsage = estimatedUsage;
            }
            logRecord.setPromptTokens(actualUsage.getPromptTokens());
            logRecord.setCompletionTokens(actualUsage.getCompletionTokens());

            // 计算实际配额和结算
            BigDecimal actualQuota = BigDecimal.ONE;
            TextQuotaSummary actualSummary = null;
            if (!Boolean.TRUE.equals(unlimitedQuota)) {
                actualSummary = billingService.calculateTextQuotaSummary(pricing, actualUsage, BigDecimal.ONE);
                actualQuota = actualSummary.getQuota();
                
                // 后结算
                billingService.settle(userId, tokenId, actualQuota, preConsumedQuota, null);
            }

            // 生成 other 信息
            String otherInfo = null;
            if (actualSummary != null) {
                otherInfo = logInfoGenerator.generateTextOtherInfoAsJson(
                    request, 
                    info, 
                    actualSummary.getModelRatio(), 
                    actualSummary.getGroupRatio(), 
                    actualSummary.getCompletionRatio(), 
                    actualSummary.getCacheTokens(), 
                    actualSummary.getCacheRatio(), 
                    actualSummary.getModelPrice(),
                        BigDecimal.ONE
                );
            } else {
                otherInfo = logInfoGenerator.generateTextOtherInfoAsJson(
                    request, 
                    info,
                    BigDecimal.ONE,
                        BigDecimal.ONE,
                        BigDecimal.ONE,
                    0,
                        BigDecimal.ONE,
                        BigDecimal.ONE,
                        BigDecimal.ONE
                );
            }
            logRecord.setOther(otherInfo);

            // 记录输入和输出内容
            logRecord.setInContent(requestBody);
            logRecord.setContent(info.getResponseBody());

            // 保存消费日志
            logRecord.setQuota(actualQuota);
            logService.save(logRecord);

            log.info("[{}] Request completed in {}ms, Quota: {}", requestId, useTime, actualQuota);

        } catch (Exception e) {
            log.error("[{}] Relay error: {}", requestId, e.getMessage(), e);
            if (!response.isCommitted()) {
                sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
            }
            logRecord.setContent("Error: " + e.getMessage());
            logRecord.setQuota(BigDecimal.ZERO);
            
            // 出错时退还预扣费
            try {
                Long userId = (Long) request.getAttribute("user_id");
                Long tokenId = (Long) request.getAttribute("token_id");
                Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");
                
                if (!Boolean.TRUE.equals(unlimitedQuota) && preConsumedQuota.compareTo(BigDecimal.ZERO) > 0) {
                    billingService.refund(userId, tokenId, preConsumedQuota, null);
                }
                
                logService.save(logRecord);
            } catch (Exception ex) {
                log.error("Failed to save log or refund: {}", ex.getMessage());
            }
        }
    }

    private Map extractHeaders(HttpServletRequest request) {
        Map headers = new HashMap();
        Enumeration headerNames = request.getHeaderNames();
        while (headerNames.hasMoreElements()) {
            String headerName = (String) headerNames.nextElement();
            headers.put(headerName, request.getHeader(headerName));
        }
        return headers;
    }

    private void sendError(HttpServletResponse response, HttpStatus status, String message) {
        try {
            response.setStatus(status.value());
            response.setContentType("application/json; charset=UTF-8");
            Map error = new HashMap();
            Map errorDetail = new HashMap();
            errorDetail.put("message", message);
            error.put("error", errorDetail);
            response.getWriter().write(JsonUtil.toJson(error));
        } catch (Exception e) {
            log.error("Failed to send error response: {}", e.getMessage());
        }
    }
}
