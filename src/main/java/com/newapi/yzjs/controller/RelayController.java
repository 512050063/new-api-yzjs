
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
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.util.JsonUtil;
import com.newapi.util.TokenUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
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
    private final IChannelService channelService;
    private final IUserService userService;
    private final IBillingService billingService;
    private final ILogService logService;

    @GetMapping("/v1/models")
    public void listModels(HttpServletRequest request, HttpServletResponse response) {
        try {
            response.setStatus(HttpStatus.OK.value());
            response.setContentType("application/json; charset=UTF-8");
            
            List<String> enabledModels = channelService.getEnabledModels();
            List<OpenAIModelsResponse.OpenAIModel> modelList = new java.util.ArrayList<>();
            
            for (String modelName : enabledModels) {
                modelList.add(OpenAIModelsResponse.OpenAIModel.builder()
                        .id(modelName)
                        .object("model")
                        .created(1626777600L)
                        .ownedBy("new-api")
                        .build());
            }
            
            OpenAIModelsResponse modelsResponse = OpenAIModelsResponse.builder()
                    .object("list")
                    .data(modelList)
                    .build();
            
            response.getWriter().write(JsonUtil.toJson(modelsResponse));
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

    @PostMapping("/v1/video/generations")
    public void relayVideoGenerations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.VIDEO_GENERATIONS);
    }

    @PostMapping("/v1/audio/transcriptions")
    public void relayAudioTranscriptions(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.AUDIO_TRANSCRIPTIONS);
    }

    @PostMapping("/v1/messages")
    public void relayClaudeMessages(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.CLAUDE_MESSAGES);
    }

    // ========== Task 2: 基础 relay 端点 ==========

    @PostMapping("/v1/audio/translations")
    public void relayAudioTranslations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.AUDIO_TRANSLATIONS);
    }

    @PostMapping("/v1/images/edits")
    public void relayImagesEdits(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.IMAGES_EDITS);
    }

    @PostMapping("/v1/moderations")
    public void relayModerations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.MODERATIONS);
    }

    @PostMapping("/v1/rerank")
    public void relayRerank(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.RERANK);
    }

    // ========== Task 3: Gemini 代理端点 ==========

    @PostMapping("/v1beta/models/{model}:generateContent")
    public void relayGeminiGenerateContent(HttpServletRequest request, HttpServletResponse response,
                                            @PathVariable String model) {
        handleRelay(request, response, RelayMode.GEMINI_RELAY);
    }

    @PostMapping("/v1beta/models/{model}:streamGenerateContent")
    public void relayGeminiStreamGenerateContent(HttpServletRequest request, HttpServletResponse response,
                                                  @PathVariable String model) {
        handleRelay(request, response, RelayMode.GEMINI_RELAY);
    }

    // ========== Task 4: 未实现接口统一处理 ==========

    private void sendNotImplemented(HttpServletResponse response, String endpoint) {
        try {
            response.setStatus(HttpStatus.NOT_IMPLEMENTED.value());
            response.setContentType("application/json; charset=UTF-8");
            Map error = new HashMap();
            Map errorDetail = new HashMap();
            errorDetail.put("message", "此接口尚未实现: " + endpoint);
            errorDetail.put("type", "not_implemented");
            errorDetail.put("code", "not_implemented");
            error.put("error", errorDetail);
            response.getWriter().write(JsonUtil.toJson(error));
        } catch (Exception e) {
            log.error("Failed to send not implemented response: {}", e.getMessage());
        }
    }

    // --- Files ---
    @GetMapping("/v1/files")
    public void listFiles(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "GET /v1/files");
    }

    @PostMapping("/v1/files")
    public void uploadFile(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "POST /v1/files");
    }

    @DeleteMapping("/v1/files/{file_id}")
    public void deleteFile(HttpServletRequest request, HttpServletResponse response,
                           @PathVariable String file_id) {
        sendNotImplemented(response, "DELETE /v1/files/" + file_id);
    }

    @GetMapping("/v1/files/{file_id}")
    public void retrieveFile(HttpServletRequest request, HttpServletResponse response,
                             @PathVariable String file_id) {
        sendNotImplemented(response, "GET /v1/files/" + file_id);
    }

    @GetMapping("/v1/files/{file_id}/content")
    public void fileContent(HttpServletRequest request, HttpServletResponse response,
                            @PathVariable String file_id) {
        sendNotImplemented(response, "GET /v1/files/" + file_id + "/content");
    }

    // --- Assistants ---
    @PostMapping("/v1/assistants")
    public void createAssistant(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "POST /v1/assistants");
    }

    @GetMapping("/v1/assistants")
    public void listAssistants(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "GET /v1/assistants");
    }

    // --- Threads ---
    @PostMapping("/v1/threads")
    public void createThread(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "POST /v1/threads");
    }

    @GetMapping("/v1/threads/{thread_id}")
    public void retrieveThread(HttpServletRequest request, HttpServletResponse response,
                               @PathVariable String thread_id) {
        sendNotImplemented(response, "GET /v1/threads/" + thread_id);
    }

    // --- Batches ---
    @PostMapping("/v1/batches")
    public void createBatch(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "POST /v1/batches");
    }

    @GetMapping("/v1/batches/{batch_id}")
    public void retrieveBatch(HttpServletRequest request, HttpServletResponse response,
                              @PathVariable String batch_id) {
        sendNotImplemented(response, "GET /v1/batches/" + batch_id);
    }

    @GetMapping("/v1/batches")
    public void listBatches(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "GET /v1/batches");
    }

    @PostMapping("/v1/batches/{batch_id}/cancel")
    public void cancelBatch(HttpServletRequest request, HttpServletResponse response,
                            @PathVariable String batch_id) {
        sendNotImplemented(response, "POST /v1/batches/" + batch_id + "/cancel");
    }

    // --- Fine-tuning ---
    @PostMapping("/v1/fine_tuning/jobs")
    public void createFineTuningJob(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "POST /v1/fine_tuning/jobs");
    }

    @GetMapping("/v1/fine_tuning/jobs")
    public void listFineTuningJobs(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "GET /v1/fine_tuning/jobs");
    }

    @GetMapping("/v1/fine_tuning/jobs/{job_id}")
    public void retrieveFineTuningJob(HttpServletRequest request, HttpServletResponse response,
                                      @PathVariable String job_id) {
        sendNotImplemented(response, "GET /v1/fine_tuning/jobs/" + job_id);
    }

    @PostMapping("/v1/fine_tuning/jobs/{job_id}/cancel")
    public void cancelFineTuningJob(HttpServletRequest request, HttpServletResponse response,
                                    @PathVariable String job_id) {
        sendNotImplemented(response, "POST /v1/fine_tuning/jobs/" + job_id + "/cancel");
    }

    @GetMapping("/v1/fine_tuning/jobs/{job_id}/events")
    public void listFineTuningEvents(HttpServletRequest request, HttpServletResponse response,
                                     @PathVariable String job_id) {
        sendNotImplemented(response, "GET /v1/fine_tuning/jobs/" + job_id + "/events");
    }

    // --- Uploads ---
    @PostMapping("/v1/uploads")
    public void createUpload(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "POST /v1/uploads");
    }

    @PostMapping("/v1/uploads/{upload_id}/parts")
    public void addUploadPart(HttpServletRequest request, HttpServletResponse response,
                              @PathVariable String upload_id) {
        sendNotImplemented(response, "POST /v1/uploads/" + upload_id + "/parts");
    }

    @PostMapping("/v1/uploads/{upload_id}/complete")
    public void completeUpload(HttpServletRequest request, HttpServletResponse response,
                               @PathVariable String upload_id) {
        sendNotImplemented(response, "POST /v1/uploads/" + upload_id + "/complete");
    }

    @PostMapping("/v1/uploads/{upload_id}/cancel")
    public void cancelUpload(HttpServletRequest request, HttpServletResponse response,
                             @PathVariable String upload_id) {
        sendNotImplemented(response, "POST /v1/uploads/" + upload_id + "/cancel");
    }

    // --- Messages ---
    @PostMapping("/v1/threads/{thread_id}/messages")
    public void createMessage(HttpServletRequest request, HttpServletResponse response,
                              @PathVariable String thread_id) {
        sendNotImplemented(response, "POST /v1/threads/" + thread_id + "/messages");
    }

    @GetMapping("/v1/threads/{thread_id}/messages")
    public void listMessages(HttpServletRequest request, HttpServletResponse response,
                             @PathVariable String thread_id) {
        sendNotImplemented(response, "GET /v1/threads/" + thread_id + "/messages");
    }

    @GetMapping("/v1/threads/{thread_id}/messages/{message_id}")
    public void retrieveMessage(HttpServletRequest request, HttpServletResponse response,
                                @PathVariable String thread_id, @PathVariable String message_id) {
        sendNotImplemented(response, "GET /v1/threads/" + thread_id + "/messages/" + message_id);
    }

    @PostMapping("/v1/threads/{thread_id}/messages/{message_id}")
    public void modifyMessage(HttpServletRequest request, HttpServletResponse response,
                              @PathVariable String thread_id, @PathVariable String message_id) {
        sendNotImplemented(response, "POST /v1/threads/" + thread_id + "/messages/" + message_id);
    }

    @DeleteMapping("/v1/threads/{thread_id}/messages/{message_id}")
    public void deleteMessage(HttpServletRequest request, HttpServletResponse response,
                              @PathVariable String thread_id, @PathVariable String message_id) {
        sendNotImplemented(response, "DELETE /v1/threads/" + thread_id + "/messages/" + message_id);
    }

    // --- Runs ---
    @PostMapping("/v1/threads/{thread_id}/runs")
    public void createRun(HttpServletRequest request, HttpServletResponse response,
                          @PathVariable String thread_id) {
        sendNotImplemented(response, "POST /v1/threads/" + thread_id + "/runs");
    }

    @GetMapping("/v1/threads/{thread_id}/runs")
    public void listRuns(HttpServletRequest request, HttpServletResponse response,
                         @PathVariable String thread_id) {
        sendNotImplemented(response, "GET /v1/threads/" + thread_id + "/runs");
    }

    @GetMapping("/v1/threads/{thread_id}/runs/{run_id}")
    public void retrieveRun(HttpServletRequest request, HttpServletResponse response,
                            @PathVariable String thread_id, @PathVariable String run_id) {
        sendNotImplemented(response, "GET /v1/threads/" + thread_id + "/runs/" + run_id);
    }

    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}")
    public void modifyRun(HttpServletRequest request, HttpServletResponse response,
                          @PathVariable String thread_id, @PathVariable String run_id) {
        sendNotImplemented(response, "POST /v1/threads/" + thread_id + "/runs/" + run_id);
    }

    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}/cancel")
    public void cancelRun(HttpServletRequest request, HttpServletResponse response,
                          @PathVariable String thread_id, @PathVariable String run_id) {
        sendNotImplemented(response, "POST /v1/threads/" + thread_id + "/runs/" + run_id + "/cancel");
    }

    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}/submit_tool_outputs")
    public void submitToolOutputs(HttpServletRequest request, HttpServletResponse response,
                                  @PathVariable String thread_id, @PathVariable String run_id) {
        sendNotImplemented(response, "POST /v1/threads/" + thread_id + "/runs/" + run_id + "/submit_tool_outputs");
    }

    // --- Vector Stores ---
    @PostMapping("/v1/vector_stores")
    public void createVectorStore(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "POST /v1/vector_stores");
    }

    @GetMapping("/v1/vector_stores")
    public void listVectorStores(HttpServletRequest request, HttpServletResponse response) {
        sendNotImplemented(response, "GET /v1/vector_stores");
    }

    @GetMapping("/v1/vector_stores/{vector_store_id}")
    public void retrieveVectorStore(HttpServletRequest request, HttpServletResponse response,
                                    @PathVariable String vector_store_id) {
        sendNotImplemented(response, "GET /v1/vector_stores/" + vector_store_id);
    }

    @PostMapping("/v1/vector_stores/{vector_store_id}")
    public void modifyVectorStore(HttpServletRequest request, HttpServletResponse response,
                                  @PathVariable String vector_store_id) {
        sendNotImplemented(response, "POST /v1/vector_stores/" + vector_store_id);
    }

    @DeleteMapping("/v1/vector_stores/{vector_store_id}")
    public void deleteVectorStore(HttpServletRequest request, HttpServletResponse response,
                                  @PathVariable String vector_store_id) {
        sendNotImplemented(response, "DELETE /v1/vector_stores/" + vector_store_id);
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
            if (pricing == null) {
                sendError(response, HttpStatus.PAYMENT_REQUIRED, "模型需要配置定价");
                logRecord.setQuota(BigDecimal.valueOf(-1));
                logRecord.setContent("模型需要配置定价");
                logService.recordLog(logRecord);
                return;
            }
            
            // 计算预扣费配额
            TextQuotaSummary estimatedSummary = billingService.calculateTextQuotaSummary(pricing, estimatedUsage, BigDecimal.ONE);
            preConsumedQuota = estimatedSummary.getQuota();

            // 预扣费
            if (!Boolean.TRUE.equals(unlimitedQuota)) {
                if (!billingService.checkUserAndTokenQuota(userId, tokenId, preConsumedQuota)) {
                    sendError(response, HttpStatus.PAYMENT_REQUIRED, "账户配额不足");
                    logRecord.setQuota(BigDecimal.valueOf(-1));
                    logRecord.setContent("账户配额不足");
                    logService.recordLog(logRecord);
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
            if (Boolean.TRUE.equals(unlimitedQuota)) {
                actualSummary = billingService.calculateTextQuotaSummary(pricing, actualUsage, BigDecimal.ONE);
                actualQuota = actualSummary.getQuota();
                
                // 后结算
                billingService.settle(userId, tokenId, actualQuota, preConsumedQuota, null);
            }

            // 生成 other 信息
            String otherInfo = JsonUtil.toJson(pricing);;
            logRecord.setOther(otherInfo);

            // 保存消费日志
            logRecord.setQuota(actualQuota);
            logService.recordConsumeLog(logRecord);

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
                
                logService.recordLog(logRecord);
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


    private void appendRequestPath(HttpServletRequest request, RelayInfo relayInfo, Map<String, Object> other) {
        if (other == null) {
            return;
        }
        if (request != null && request.getRequestURI() != null && !request.getRequestURI().isEmpty()) {
            other.put("request_path", request.getRequestURI());
            return;
        }
        if (relayInfo != null && relayInfo.getRequestPath() != null && !relayInfo.getRequestPath().isEmpty()) {
            String path = relayInfo.getRequestPath();
            int idx = path.indexOf('?');
            if (idx != -1) {
                path = path.substring(0, idx);
            }
            other.put("request_path", path);
        }
    }
}
