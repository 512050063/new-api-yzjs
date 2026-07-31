//
//package com.newapi.yzjs.controller;
//
//import cn.hutool.json.JSON;
//import cn.hutool.json.JSONObject;
//import cn.hutool.json.JSONUtil;
//import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
//import com.google.gson.JsonObject;
//import com.newapi.yzjs.constant.Constants;
//import com.newapi.yzjs.dto.TextQuotaSummary;
//import com.newapi.yzjs.dto.openai.GeneralOpenAIRequest;
//import com.newapi.yzjs.dto.openai.Usage;
//import com.newapi.yzjs.entity.Channel;
//import com.newapi.yzjs.entity.Log;
//import com.newapi.yzjs.entity.Pricing;
//import com.newapi.yzjs.entity.User;
//import com.newapi.yzjs.entity.dto.OpenAIModelsResponse;
//
//import com.newapi.yzjs.entity.vo.ChannelVo;
//import com.newapi.yzjs.relay.channel.AdaptorFactory;
//import com.newapi.yzjs.relay.channel.ChannelAdaptor;
//import com.newapi.yzjs.relay.channel.ChannelSelector;
//import com.newapi.yzjs.relay.common.RelayInfo;
//import com.newapi.yzjs.relay.common.MuxApiUrl;
//import com.newapi.yzjs.relay.constant.ApiType;
//import com.newapi.yzjs.relay.constant.RelayMode;
//import com.newapi.yzjs.service.IBillingService;
//import com.newapi.yzjs.service.IChannelService;
//import com.newapi.yzjs.service.ILogService;
//import com.newapi.yzjs.service.IUserService;
//import com.newapi.util.JsonUtil;
//import com.newapi.util.TokenUtils;
//
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import okhttp3.OkHttpClient;
//import okhttp3.Request;
//import okhttp3.Response;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.web.bind.annotation.*;
//
//import java.io.IOException;
//import java.math.BigDecimal;
//import java.util.*;
//
//@Slf4j
//@RestController
//@RequestMapping
//@RequiredArgsConstructor
//public class RelayController {
//
//
//    private final ChannelSelector channelSelector;
//    private final IChannelService channelService;
//    private final IUserService userService;
//    private final IBillingService billingService;
//    private final ILogService logService;
//
//
//
//    @GetMapping("/v1/models")
//    public void listModels(HttpServletRequest request, HttpServletResponse response) {
//        try {
//            response.setStatus(HttpStatus.OK.value());
//            response.setContentType("application/json; charset=UTF-8");
//
//            List<String> enabledModels = channelService.getEnabledModels();
//            List<OpenAIModelsResponse.OpenAIModel> modelList = new java.util.ArrayList<>();
//
//            for (String modelName : enabledModels) {
//                modelList.add(OpenAIModelsResponse.OpenAIModel.builder()
//                        .id(modelName)
//                        .object("model")
//                        .created(1626777600L)
//                        .ownedBy("new-api")
//                        .build());
//            }
//
//            OpenAIModelsResponse modelsResponse = OpenAIModelsResponse.builder()
//                    .object("list")
//                    .data(modelList)
//                    .build();
//
//            response.getWriter().write(JsonUtil.toJson(modelsResponse));
//        } catch (Exception e) {
//            log.error("Failed to list models", e);
//            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to list models");
//        }
//    }
//
//    @GetMapping("/v1/models/{model}")
//    public void retrieveModel(HttpServletRequest request, HttpServletResponse response, @PathVariable String model) {
//        try {
//            response.setStatus(HttpStatus.OK.value());
//            response.setContentType("application/json; charset=UTF-8");
//            OpenAIModelsResponse.OpenAIModel modelResponse = OpenAIModelsResponse.OpenAIModel.builder()
//                    .id(model)
//                    .object("model")
//                    .created(1626777600L)
//                    .ownedBy("new-api")
//                    .build();
//            response.getWriter().write(JsonUtil.toJson(modelResponse));
//        } catch (Exception e) {
//            log.error("Failed to retrieve model", e);
//            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to retrieve model");
//        }
//    }
//
//    @PostMapping("/v1/chat/completions")
//    public void relayChatCompletions(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.CHAT_COMPLETIONS);
//    }
//
//    @PostMapping("/v1/completions")
//    public void relayCompletions(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.COMPLETIONS);
//    }
//
//    @PostMapping("/v1/embeddings")
//    public void relayEmbeddings(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.EMBEDDINGS);
//    }
//
//    @PostMapping("/v1/images/generations")
//    public void relayImagesGenerations(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.IMAGES_GENERATIONS);
//    }
//
//    @PostMapping("/v1/video/generations")
//    public void relayVideoGenerations(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.VIDEO_GENERATIONS);
//    }
//
//    @PostMapping("/v1/videos/generations")
//    public void relayVideosGenerations(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.VIDEOS_GENERATIONS_PLURAL);
//    }
//
//    @PostMapping("/v1/videos")
//    public void relayVideos(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.VIDEOS);
//    }
//
//    @GetMapping("/v1/video/generations/{task_id}")
//    public void getVideoGenerations(HttpServletRequest httpRequest, HttpServletResponse httpResponse,@PathVariable String task_id) throws IOException {
//        LambdaQueryWrapper<Log> logQueryWrapper = new LambdaQueryWrapper<>();
//        logQueryWrapper.eq(Log::getTaskId, task_id);
//        Log resultLog = logService.getOne(logQueryWrapper);
//        Long currentUserId = (Long) httpRequest.getAttribute("user_id");
//        if (currentUserId == null) {
//            sendError(httpResponse, HttpStatus.UNAUTHORIZED, "未授权");
//            return;
//        }
//        if (!isTaskOwnedByUser(resultLog, currentUserId)) {
//            sendError(httpResponse, HttpStatus.NOT_FOUND, "任务不存在");
//            return;
//        }
//        Channel channel = channelService.getChannelByIdWithKey(resultLog.getChannelId());
//        if (channel == null) {
//            sendError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "渠道不存在");
//            return;
//        }
//        OkHttpClient client = new OkHttpClient();
//        // 设置响应头：JSON格式 + UTF-8编码
//        httpResponse.setContentType("application/json;charset=UTF-8");
//        httpResponse.setCharacterEncoding("UTF-8");
//        String path = httpRequest.getRequestURI().replace("/token-api", "");
//        String baseUrl = channel.getBaseUrl();
//        // 构建请求
//        Request request = new Request.Builder()
//                .url(baseUrl+path)
//                .addHeader("Authorization", "Bearer "+channel.getKey())
//                .build();
//        // 发送请求
//        try (Response response = client.newCall(request).execute()) {
//            // 把目标接口返回的内容直接回写给调用方
//            httpResponse.getWriter().write(response.body().string());
//        } catch (IOException e) {
//            // 异常时返回错误信息
//            httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
//            httpResponse.getWriter().write("{\"error\":\"请求第三方接口失败：" + e.getMessage() + "\"}");
//            e.printStackTrace();
//        }
//    }
//
//
//    @PostMapping("/v1/audio/transcriptions")
//    public void relayAudioTranscriptions(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.AUDIO_TRANSCRIPTIONS);
//    }
//
//    @PostMapping("/v1/messages")
//    public void relayClaudeMessages(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.CLAUDE_MESSAGES);
//    }
//
//    // ========== Task 2: 基础 relay 端点 ==========
//
//    @PostMapping("/v1/audio/translations")
//    public void relayAudioTranslations(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.AUDIO_TRANSLATIONS);
//    }
//
//    @PostMapping("/v1/audio/speech")
//    public void relayAudioSpeech(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.AUDIO_SPEECH);
//    }
//
//    @PostMapping("/v1/images/edits")
//    public void relayImagesEdits(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.IMAGES_EDITS);
//    }
//
//    @PostMapping("/v1/moderations")
//    public void relayModerations(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.MODERATIONS);
//    }
//
//    @PostMapping("/v1/rerank")
//    public void relayRerank(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.RERANK);
//    }
//
//    @PostMapping("/v1/responses")
//    public void relayResponses(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.RESPONSES);
//    }
//
//    // ========== Task 3: Gemini 代理端点 ==========
//
//    @PostMapping("/v1beta/models/{model}:generateContent")
//    public void relayGeminiGenerateContent(HttpServletRequest request, HttpServletResponse response,
//                                            @PathVariable String model) {
//        handleRelay(request, response, RelayMode.GEMINI_RELAY);
//    }
//
//    @PostMapping("/v1beta/models/{model}:streamGenerateContent")
//    public void relayGeminiStreamGenerateContent(HttpServletRequest request, HttpServletResponse response,
//                                                  @PathVariable String model) {
//        handleRelay(request, response, RelayMode.GEMINI_RELAY);
//    }
//
//    @PostMapping("/v1beta/models/{model}:embedContent")
//    public void relayGeminiEmbedContent(HttpServletRequest request, HttpServletResponse response,
//                                        @PathVariable String model) {
//        handleRelay(request, response, RelayMode.GEMINI_EMBED);
//    }
//
//    @PostMapping("/v1beta/models/{model}:predict")
//    public void relayGeminiPredict(HttpServletRequest request, HttpServletResponse response,
//                                   @PathVariable String model) {
//        handleRelay(request, response, RelayMode.GEMINI_PREDICT);
//    }
//
//    @GetMapping("/v1beta/models")
//    public void listGeminiModels(HttpServletRequest request, HttpServletResponse response) {
//        try {
//            response.setStatus(HttpStatus.OK.value());
//            response.setContentType("application/json; charset=UTF-8");
//
//            // 返回 Gemini 格式的模型列表
//            Map<String, Object> modelsResponse = new HashMap<>();
//            List<Map<String, Object>> models = new java.util.ArrayList<>();
//
//            List<String> enabledModels = channelService.getEnabledModels();
//            for (String modelName : enabledModels) {
//                Map<String, Object> model = new HashMap<>();
//                model.put("name", modelName);
//                model.put("version", "001");
//                model.put("displayName", modelName);
//                model.put("description", "AI Model");
//                model.put("inputTokenLimit", 30720);
//                model.put("outputTokenLimit", 2048);
//                model.put("supportedGenerationMethods", java.util.Arrays.asList("generateContent", "countTokens"));
//                models.add(model);
//            }
//
//            modelsResponse.put("models", models);
//            response.getWriter().write(JsonUtil.toJson(modelsResponse));
//        } catch (Exception e) {
//            log.error("Failed to list Gemini models", e);
//            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to list models");
//        }
//    }
//
//    // ========== Task 4: 视频平台代理端点 ==========
//
//    @PostMapping("/jimeng/")
//    public void relayJimeng(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.JIMENG);
//    }
//
//    @PostMapping("/kling/")
//    public void relayKling(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.KLING);
//    }
//
//    // ========== MUX Video API 端点 ==========
//
//    /**
//     * 创建 MUX 视频生成任务
//     * POST /v3/contents/generations/tasks
//     */
//    @PostMapping("/v3/contents/generations/tasks")
//    public void createMuxVideoTask(HttpServletRequest request, HttpServletResponse response) {
//        long startTime = System.currentTimeMillis();
//        String requestId = TokenUtils.generateRequestId();
//        Log logRecord = new Log();
//        logRecord.setRequestId(requestId);
//        logRecord.setType(Constants.LOG_TYPE_CONSUME);
//        logRecord.setCreatedAt(new Date());
//
//        BigDecimal preConsumedQuota = BigDecimal.ZERO;
//
//        try {
//            Long userId = (Long) request.getAttribute("user_id");
//            Long tokenId = (Long) request.getAttribute("token_id");
//            String tokenName = (String) request.getAttribute("token_name");
//            String tokenGroup = (String) request.getAttribute("token_group");
//            String clientIp = TokenUtils.getClientIP(request);
//
//            if (userId == null) {
//                sendMuxError(response, HttpStatus.UNAUTHORIZED, "未授权");
//                return;
//            }
//
//            logRecord.setUserId(userId.intValue());
//            logRecord.setTokenId(tokenId);
//            logRecord.setTokenName(tokenName);
//            logRecord.setGroup(tokenGroup);
//            logRecord.setIp(clientIp);
//
//            // 读取请求体
//            request.setCharacterEncoding("UTF-8");
//            String requestBody = request.getReader().lines().reduce("", (accumulator, actual) -> accumulator + actual);
//
//            if (requestBody == null || requestBody.isEmpty()) {
//                sendMuxError(response, HttpStatus.BAD_REQUEST, "请求体不能为空");
//                return;
//            }
//
//            JSONObject requestJson = JSONUtil.parseObj(requestBody);
//            String modelName = requestJson.getStr("model");
//            requestJson.set("request_id", requestId);
//
//            if (modelName == null || modelName.isEmpty()) {
//                sendMuxError(response, HttpStatus.BAD_REQUEST, "model 参数不能为空");
//                return;
//            }
//            if (!isModelAllowedByToken(
//                    (Boolean) request.getAttribute("token_model_limit_enabled"),
//                    (String) request.getAttribute("token_model_limit"),
//                    modelName)) {
//                sendMuxError(response, HttpStatus.FORBIDDEN, "当前令牌不允许使用模型: " + modelName);
//                return;
//            }
//
//            logRecord.setModelName(modelName);
//            logRecord.setIsStream(false);
//
//            // 选择渠道
//            Channel channel = channelSelector.selectChannel(modelName, tokenGroup);
//            if (channel == null) {
//                sendMuxError(response, HttpStatus.NOT_FOUND, "没有找到适合模型的渠道: " + modelName);
//                logRecord.setQuota(BigDecimal.valueOf(-1));
//                logRecord.setContent("没有找到适合模型的渠道");
//                logService.recordLog(logRecord);
//                return;
//            }
//
//
//            logRecord.setChannelId(channel.getId());
//            logRecord.setChannelName(channel.getName());
//
//            log.info("[{}] MUX Video relay: {} {} -> Channel: {}, Model: {}",
//                requestId, request.getMethod(), request.getRequestURI(),
//                channel.getName(), modelName);
//
//            User user = userService.getById(userId);
//            if (user.getQuota().compareTo(BigDecimal.ZERO) <0) {
//                sendMuxError(response, HttpStatus.PAYMENT_REQUIRED, "账户余额不足");
//            }
//            // 获取定价信息
//            Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");
//
//            Pricing pricing = billingService.getPricing(modelName);
//            if (pricing == null) {
//                sendMuxError(response, HttpStatus.PAYMENT_REQUIRED, "模型需要配置定价");
//                logRecord.setQuota(BigDecimal.valueOf(-1));
//                logRecord.setContent("模型需要配置定价");
//                logService.recordLog(logRecord);
//                return;
//            }
//
//            // 计算预扣费配额（按次计费）
//            BigDecimal modelPrice = pricing.getModelPrice();
//            if (modelPrice == null) {
//                modelPrice = BigDecimal.ZERO;
//            }
//            preConsumedQuota = modelPrice;
//
//            // 预扣费
//            if (!Boolean.TRUE.equals(unlimitedQuota)) {
//                if (!billingService.checkUserAndTokenQuota(userId, tokenId, preConsumedQuota)) {
//                    sendMuxError(response, HttpStatus.PAYMENT_REQUIRED, "账户配额不足");
//                    logRecord.setQuota(BigDecimal.valueOf(-1));
//                    logRecord.setContent("账户配额不足");
//                    logService.recordLog(logRecord);
//                    return;
//                }
//                preConsumedQuota = billingService.preConsume(userId, tokenId, preConsumedQuota, null);
//            }
//
//            // 转发请求到上游 MUX API
//            String baseUrl = channel.getBaseUrl();
//            String path = request.getRequestURI().replace("/token-api", "");
//
//            OkHttpClient client = new OkHttpClient();
//            okhttp3.Request upstreamRequest = new okhttp3.Request.Builder()
//                    .url(MuxApiUrl.build(baseUrl, path))
//                    .addHeader("Authorization", "Bearer " + channel.getKey())
//                    .addHeader("Content-Type", "application/json")
//                    .post(okhttp3.RequestBody.create(JSONUtil.toJsonStr(requestJson), okhttp3.MediaType.parse("application/json")))
//                    .build();
//
//            String upstreamResponseBody = null;
//            try (Response upstreamResponse = client.newCall(upstreamRequest).execute()) {
//                if (upstreamResponse.body() != null) {
//                    upstreamResponseBody = upstreamResponse.body().string();
//                }
//
//                if (!upstreamResponse.isSuccessful()) {
//                    log.error("[{}] Upstream MUX API error: {}", requestId, upstreamResponse.code());
//                    sendMuxError(response, HttpStatus.BAD_GATEWAY, "上游 API 请求失败: " + upstreamResponse.code());
//                    logRecord.setQuota(BigDecimal.ZERO);
//                    logRecord.setContent("上游 API 请求失败");
//                    logService.recordLog(logRecord);
//
//                    // 退还预扣费
//                    if (!Boolean.TRUE.equals(unlimitedQuota) && preConsumedQuota.compareTo(BigDecimal.ZERO) > 0) {
//                        billingService.refund(userId, tokenId, preConsumedQuota, null);
//                    }
//                    return;
//                }
//            }
//
//            // 解析响应获取 task_id
//            JSONObject responseJson = JSONUtil.parseObj(upstreamResponseBody);
//            String taskId = responseJson.getStr("task_id");
//
//            if (taskId == null || taskId.isEmpty()) {
//                log.error("[{}] No task_id in response", requestId);
//                sendMuxError(response, HttpStatus.BAD_GATEWAY, "上游响应缺少 task_id");
//                logRecord.setQuota(BigDecimal.ZERO);
//                logRecord.setContent("上游响应缺少 task_id");
//                logService.recordLog(logRecord);
//
//                // 退还预扣费
//                if (!Boolean.TRUE.equals(unlimitedQuota) && preConsumedQuota.compareTo(BigDecimal.ZERO) > 0) {
//                    billingService.refund(userId, tokenId, preConsumedQuota, null);
//                }
//                return;
//            }
//
//            logRecord.setTaskId(taskId);
//            logRecord.setTask_status("0"); // 未执行
//            logRecord.setOther(JsonUtil.toJson(pricing));
//
//            long useTime = (System.currentTimeMillis() - startTime) / 1000;
//            logRecord.setUseTime((int) useTime);
//            logRecord.setPromptTokens(0);
//            logRecord.setCompletionTokens(0);
//            logRecord.setQuota(preConsumedQuota);
//
//            // 保存日志
//            logService.recordConsumeLog(logRecord);
//
//            // 返回响应
//            response.setStatus(HttpStatus.OK.value());
//            response.setContentType("application/json; charset=UTF-8");
//            response.getWriter().write(upstreamResponseBody);
//
//            log.info("[{}] MUX Video task created: taskId={}, quota={}", requestId, taskId, preConsumedQuota);
//
//        } catch (Exception e) {
//            log.error("[{}] MUX Video relay error: {}", requestId, e.getMessage(), e);
//            if (!response.isCommitted()) {
//                sendMuxError(response, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
//            }
//            logRecord.setContent("Error: " + e.getMessage());
//            logRecord.setQuota(BigDecimal.ZERO);
//
//            // 出错时退还预扣费
//            try {
//                Long userId = (Long) request.getAttribute("user_id");
//                Long tokenId = (Long) request.getAttribute("token_id");
//                Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");
//
//                if (!Boolean.TRUE.equals(unlimitedQuota) && preConsumedQuota.compareTo(BigDecimal.ZERO) > 0) {
//                    billingService.refund(userId, tokenId, preConsumedQuota, null);
//                }
//
//                logService.recordLog(logRecord);
//            } catch (Exception ex) {
//                log.error("Failed to save log or refund: {}", ex.getMessage());
//            }
//        }
//    }
//
//    /**
//     * 查询 MUX 视频任务状态
//     * GET /v3/contents/generations/tasks/{task_id}
//     */
//    @GetMapping("/v3/contents/generations/tasks/{task_id}")
//    public void getMuxVideoTaskStatus(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
//                                      @PathVariable String task_id) {
//        try {
//            // 查询日志记录
//            LambdaQueryWrapper<Log> logQueryWrapper = new LambdaQueryWrapper<>();
//            logQueryWrapper.eq(Log::getTaskId, task_id);
//            Log resultLog = logService.getOne(logQueryWrapper);
//            Long currentUserId = (Long) httpRequest.getAttribute("user_id");
//            if (currentUserId == null) {
//                sendMuxError(httpResponse, HttpStatus.UNAUTHORIZED, "未授权");
//                return;
//            }
//            if (!isTaskOwnedByUser(resultLog, currentUserId)) {
//                sendMuxError(httpResponse, HttpStatus.NOT_FOUND, "任务不存在");
//                return;
//            }
//
//            // 获取渠道信息
//            Channel channel = channelService.getChannelByIdWithKey(resultLog.getChannelId());
//            if (channel == null) {
//                sendMuxError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "渠道不存在");
//                return;
//            }
//
//            // 转发请求到上游 MUX API
//            OkHttpClient client = new OkHttpClient();
//            String path = httpRequest.getRequestURI().replace("/token-api", "");
//            String baseUrl = channel.getBaseUrl();
//
//            okhttp3.Request upstreamRequest = new okhttp3.Request.Builder()
//                    .url(MuxApiUrl.build(baseUrl, path))
//                    .addHeader("Authorization", "Bearer " + channel.getKey())
//                    .get()
//                    .build();
//
//            httpResponse.setContentType("application/json;charset=UTF-8");
//            httpResponse.setCharacterEncoding("UTF-8");
//
//            try (Response upstreamResponse = client.newCall(upstreamRequest).execute()) {
//                String responseBody = upstreamResponse.body() != null ? upstreamResponse.body().string() : "";
//
//                if (!upstreamResponse.isSuccessful()) {
//                    log.error("Upstream MUX API error for task {}: {}", task_id, upstreamResponse.code());
//                    sendMuxError(httpResponse, HttpStatus.BAD_GATEWAY, "上游 API 请求失败: " + upstreamResponse.code());
//                    return;
//                }
//
//                httpResponse.getWriter().write(responseBody);
//            }
//
//        } catch (Exception e) {
//            log.error("Failed to get MUX video task status: {}", e.getMessage(), e);
//            if (!httpResponse.isCommitted()) {
//                sendMuxError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
//            }
//        }
//    }
//
//    @GetMapping("/v3/contents/generations/tasks/callback/result")
//    public void getMuxVideoTaskCallbackResult(HttpServletRequest httpRequest, HttpServletResponse httpResponse) {
//
//    }
//
//    /**
//     * 下载 MUX 视频任务结果
//     * GET /v3/contents/generations/tasks/{task_id}/result
//     */
//    @GetMapping("/v3/contents/generations/tasks/{task_id}/result")
//    public void getMuxVideoTaskResult(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
//                                      @PathVariable String task_id) {
//        try {
//            // 查询日志记录
//            LambdaQueryWrapper<Log> logQueryWrapper = new LambdaQueryWrapper<>();
//            logQueryWrapper.eq(Log::getTaskId, task_id);
//            Log resultLog = logService.getOne(logQueryWrapper);
//            Long currentUserId = (Long) httpRequest.getAttribute("user_id");
//            if (currentUserId == null) {
//                sendMuxError(httpResponse, HttpStatus.UNAUTHORIZED, "未授权");
//                return;
//            }
//            if (!isTaskOwnedByUser(resultLog, currentUserId)) {
//                sendMuxError(httpResponse, HttpStatus.NOT_FOUND, "任务不存在");
//                return;
//            }
//
//            // 获取渠道信息
//            Channel channel = channelService.getChannelByIdWithKey(resultLog.getChannelId());
//            if (channel == null) {
//                sendMuxError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "渠道不存在");
//                return;
//            }
//
//            // 转发请求到上游 MUX API
//            OkHttpClient client = new OkHttpClient();
//            String path = httpRequest.getRequestURI().replace("/token-api", "");
//            String baseUrl = channel.getBaseUrl();
//
//            okhttp3.Request upstreamRequest = new okhttp3.Request.Builder()
//                    .url(MuxApiUrl.build(baseUrl, path))
//                    .addHeader("Authorization", "Bearer " + channel.getKey())
//                    .get()
//                    .build();
//
//            httpResponse.setContentType("application/json;charset=UTF-8");
//            httpResponse.setCharacterEncoding("UTF-8");
//
//            try (Response upstreamResponse = client.newCall(upstreamRequest).execute()) {
//                String responseBody = upstreamResponse.body() != null ? upstreamResponse.body().string() : "";
//
//                if (!upstreamResponse.isSuccessful()) {
//                    log.error("Upstream MUX API error for task {} result: {}", task_id, upstreamResponse.code());
//                    sendMuxError(httpResponse, HttpStatus.BAD_GATEWAY, "上游 API 请求失败: " + upstreamResponse.code());
//                    return;
//                }
//
//                httpResponse.getWriter().write(responseBody);
//            }
//
//        } catch (Exception e) {
//            log.error("Failed to get MUX video task result: {}", e.getMessage(), e);
//            if (!httpResponse.isCommitted()) {
//                sendMuxError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
//            }
//        }
//    }
//
//    /**
//     * 发送 MUX 错误响应
//     */
//    private void sendMuxError(HttpServletResponse response, HttpStatus status, String message) {
//        try {
//            response.setStatus(status.value());
//            response.setContentType("application/json; charset=UTF-8");
//            Map<String, Object> errorResponse = new HashMap<>();
//            errorResponse.put("code", "error");
//            errorResponse.put("message", message);
//            response.getWriter().write(JsonUtil.toJson(errorResponse));
//        } catch (Exception e) {
//            log.error("Failed to send MUX error response: {}", e.getMessage());
//        }
//    }
//
//    // ========== Task 6: 实时语音占位端点 ==========
//
//    @GetMapping("/v1/realtime")
//    public void realtimePlaceholder(HttpServletRequest request, HttpServletResponse response) {
//        try {
//            response.setStatus(HttpStatus.NOT_IMPLEMENTED.value());
//            response.setContentType("application/json; charset=UTF-8");
//            Map<String, Object> errorResponse = new HashMap<>();
//            Map<String, Object> error = new HashMap<>();
//            error.put("message", "实时语音接口请使用 WebSocket 连接");
//            error.put("type", "not_implemented");
//            error.put("code", "websocket_required");
//            errorResponse.put("error", error);
//            response.getWriter().write(JsonUtil.toJson(errorResponse));
//        } catch (Exception e) {
//            log.error("Failed to send realtime placeholder response", e);
//        }
//    }
//
//    // --- Files ---
//    @GetMapping("/v1/files")
//    public void listFiles(HttpServletRequest request, HttpServletResponse response) {
//        handleGenericRelay(request, response, RelayMode.FILES);
//    }
//
//    @PostMapping("/v1/files")
//    public void uploadFile(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.FILES);
//    }
//
//    @DeleteMapping("/v1/files/{file_id}")
//    public void deleteFile(HttpServletRequest request, HttpServletResponse response,
//                           @PathVariable String file_id) {
//        handleGenericRelay(request, response, RelayMode.FILES);
//    }
//
//    @GetMapping("/v1/files/{file_id}")
//    public void retrieveFile(HttpServletRequest request, HttpServletResponse response,
//                             @PathVariable String file_id) {
//        handleGenericRelay(request, response, RelayMode.FILES);
//    }
//
//    @GetMapping("/v1/files/{file_id}/content")
//    public void fileContent(HttpServletRequest request, HttpServletResponse response,
//                            @PathVariable String file_id) {
//        handleGenericRelay(request, response, RelayMode.FILES);
//    }
//
//    // --- Assistants ---
//    @PostMapping("/v1/assistants")
//    public void createAssistant(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.ASSISTANTS);
//    }
//
//    @GetMapping("/v1/assistants")
//    public void listAssistants(HttpServletRequest request, HttpServletResponse response) {
//        handleGenericRelay(request, response, RelayMode.ASSISTANTS);
//    }
//
//    // --- Threads ---
//    @PostMapping("/v1/threads")
//    public void createThread(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.THREADS);
//    }
//
//    @GetMapping("/v1/threads/{thread_id}")
//    public void retrieveThread(HttpServletRequest request, HttpServletResponse response,
//                               @PathVariable String thread_id) {
//        handleGenericRelay(request, response, RelayMode.THREADS);
//    }
//
//    // --- Batches ---
//    @PostMapping("/v1/batches")
//    public void createBatch(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.BATCHES);
//    }
//
//    @GetMapping("/v1/batches/{batch_id}")
//    public void retrieveBatch(HttpServletRequest request, HttpServletResponse response,
//                              @PathVariable String batch_id) {
//        handleGenericRelay(request, response, RelayMode.BATCHES);
//    }
//
//    @GetMapping("/v1/batches")
//    public void listBatches(HttpServletRequest request, HttpServletResponse response) {
//        handleGenericRelay(request, response, RelayMode.BATCHES);
//    }
//
//    @PostMapping("/v1/batches/{batch_id}/cancel")
//    public void cancelBatch(HttpServletRequest request, HttpServletResponse response,
//                            @PathVariable String batch_id) {
//        handleRelay(request, response, RelayMode.BATCHES);
//    }
//
//    // --- Fine-tuning ---
//    @PostMapping("/v1/fine_tuning/jobs")
//    public void createFineTuningJob(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.FINE_TUNING);
//    }
//
//    @GetMapping("/v1/fine_tuning/jobs")
//    public void listFineTuningJobs(HttpServletRequest request, HttpServletResponse response) {
//        handleGenericRelay(request, response, RelayMode.FINE_TUNING);
//    }
//
//    @GetMapping("/v1/fine_tuning/jobs/{job_id}")
//    public void retrieveFineTuningJob(HttpServletRequest request, HttpServletResponse response,
//                                      @PathVariable String job_id) {
//        handleGenericRelay(request, response, RelayMode.FINE_TUNING);
//    }
//
//    @PostMapping("/v1/fine_tuning/jobs/{job_id}/cancel")
//    public void cancelFineTuningJob(HttpServletRequest request, HttpServletResponse response,
//                                    @PathVariable String job_id) {
//        handleRelay(request, response, RelayMode.FINE_TUNING);
//    }
//
//    @GetMapping("/v1/fine_tuning/jobs/{job_id}/events")
//    public void listFineTuningEvents(HttpServletRequest request, HttpServletResponse response,
//                                     @PathVariable String job_id) {
//        handleGenericRelay(request, response, RelayMode.FINE_TUNING);
//    }
//
//    // --- Uploads ---
//    @PostMapping("/v1/uploads")
//    public void createUpload(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.UPLOADS);
//    }
//
//    @PostMapping("/v1/uploads/{upload_id}/parts")
//    public void addUploadPart(HttpServletRequest request, HttpServletResponse response,
//                              @PathVariable String upload_id) {
//        handleRelay(request, response, RelayMode.UPLOADS);
//    }
//
//    @PostMapping("/v1/uploads/{upload_id}/complete")
//    public void completeUpload(HttpServletRequest request, HttpServletResponse response,
//                               @PathVariable String upload_id) {
//        handleRelay(request, response, RelayMode.UPLOADS);
//    }
//
//    @PostMapping("/v1/uploads/{upload_id}/cancel")
//    public void cancelUpload(HttpServletRequest request, HttpServletResponse response,
//                             @PathVariable String upload_id) {
//        handleRelay(request, response, RelayMode.UPLOADS);
//    }
//
//    // --- Messages ---
//    @PostMapping("/v1/threads/{thread_id}/messages")
//    public void createMessage(HttpServletRequest request, HttpServletResponse response,
//                              @PathVariable String thread_id) {
//        handleRelay(request, response, RelayMode.MESSAGES);
//    }
//
//    @GetMapping("/v1/threads/{thread_id}/messages")
//    public void listMessages(HttpServletRequest request, HttpServletResponse response,
//                             @PathVariable String thread_id) {
//        handleGenericRelay(request, response, RelayMode.MESSAGES);
//    }
//
//    @GetMapping("/v1/threads/{thread_id}/messages/{message_id}")
//    public void retrieveMessage(HttpServletRequest request, HttpServletResponse response,
//                                @PathVariable String thread_id, @PathVariable String message_id) {
//        handleGenericRelay(request, response, RelayMode.MESSAGES);
//    }
//
//    @PostMapping("/v1/threads/{thread_id}/messages/{message_id}")
//    public void modifyMessage(HttpServletRequest request, HttpServletResponse response,
//                              @PathVariable String thread_id, @PathVariable String message_id) {
//        handleRelay(request, response, RelayMode.MESSAGES);
//    }
//
//    @DeleteMapping("/v1/threads/{thread_id}/messages/{message_id}")
//    public void deleteMessage(HttpServletRequest request, HttpServletResponse response,
//                              @PathVariable String thread_id, @PathVariable String message_id) {
//        handleGenericRelay(request, response, RelayMode.MESSAGES);
//    }
//
//    // --- Runs ---
//    @PostMapping("/v1/threads/{thread_id}/runs")
//    public void createRun(HttpServletRequest request, HttpServletResponse response,
//                          @PathVariable String thread_id) {
//        handleRelay(request, response, RelayMode.RUNS);
//    }
//
//    @GetMapping("/v1/threads/{thread_id}/runs")
//    public void listRuns(HttpServletRequest request, HttpServletResponse response,
//                         @PathVariable String thread_id) {
//        handleGenericRelay(request, response, RelayMode.RUNS);
//    }
//
//    @GetMapping("/v1/threads/{thread_id}/runs/{run_id}")
//    public void retrieveRun(HttpServletRequest request, HttpServletResponse response,
//                            @PathVariable String thread_id, @PathVariable String run_id) {
//        handleGenericRelay(request, response, RelayMode.RUNS);
//    }
//
//    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}")
//    public void modifyRun(HttpServletRequest request, HttpServletResponse response,
//                          @PathVariable String thread_id, @PathVariable String run_id) {
//        handleRelay(request, response, RelayMode.RUNS);
//    }
//
//    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}/cancel")
//    public void cancelRun(HttpServletRequest request, HttpServletResponse response,
//                          @PathVariable String thread_id, @PathVariable String run_id) {
//        handleRelay(request, response, RelayMode.RUNS);
//    }
//
//    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}/submit_tool_outputs")
//    public void submitToolOutputs(HttpServletRequest request, HttpServletResponse response,
//                                  @PathVariable String thread_id, @PathVariable String run_id) {
//        handleRelay(request, response, RelayMode.RUNS);
//    }
//
//    // --- Vector Stores ---
//    @PostMapping("/v1/vector_stores")
//    public void createVectorStore(HttpServletRequest request, HttpServletResponse response) {
//        handleRelay(request, response, RelayMode.VECTOR_STORES);
//    }
//
//    @GetMapping("/v1/vector_stores")
//    public void listVectorStores(HttpServletRequest request, HttpServletResponse response) {
//        handleGenericRelay(request, response, RelayMode.VECTOR_STORES);
//    }
//
//    @GetMapping("/v1/vector_stores/{vector_store_id}")
//    public void retrieveVectorStore(HttpServletRequest request, HttpServletResponse response,
//                                    @PathVariable String vector_store_id) {
//        handleGenericRelay(request, response, RelayMode.VECTOR_STORES);
//    }
//
//    @PostMapping("/v1/vector_stores/{vector_store_id}")
//    public void modifyVectorStore(HttpServletRequest request, HttpServletResponse response,
//                                  @PathVariable String vector_store_id) {
//        handleRelay(request, response, RelayMode.VECTOR_STORES);
//    }
//
//    @DeleteMapping("/v1/vector_stores/{vector_store_id}")
//    public void deleteVectorStore(HttpServletRequest request, HttpServletResponse response,
//                                  @PathVariable String vector_store_id) {
//        handleGenericRelay(request, response, RelayMode.VECTOR_STORES);
//    }
//
//    protected void handleRelay(HttpServletRequest request, HttpServletResponse response, RelayMode relayMode) {
//        long startTime = System.currentTimeMillis();
//        String requestId = TokenUtils.generateRequestId();
//        Log logRecord = new Log();
//        logRecord.setRequestId(requestId);
//        logRecord.setType(Constants.LOG_TYPE_CONSUME);
//        logRecord.setCreatedAt(new Date());
//
//        BigDecimal preConsumedQuota = BigDecimal.ONE;
//        Usage estimatedUsage = new Usage();
//        estimatedUsage.setPromptTokens(100);
//        estimatedUsage.setCompletionTokens(50);
//        estimatedUsage.setTotalTokens(150);
//
//        try {
//            Long userId = (Long) request.getAttribute("user_id");
//            Long tokenId = (Long) request.getAttribute("token_id");
//            String tokenName = (String) request.getAttribute("token_name");
//            String tokenGroup = (String) request.getAttribute("token_group");
//            String clientIp = TokenUtils.getClientIP(request);
//
//            if (userId == null) {
//                sendError(response, HttpStatus.UNAUTHORIZED, "未授权");
//                return;
//            }
//
//            logRecord.setUserId(userId.intValue());
//            logRecord.setTokenId(tokenId);
//            logRecord.setTokenName(tokenName);
//            logRecord.setGroup(tokenGroup);
//            logRecord.setIp(clientIp);
//            request.setCharacterEncoding("UTF-8");
//            String requestBody = request.getReader().lines().reduce("", (accumulator, actual) -> accumulator + actual);
//            GeneralOpenAIRequest openAIRequest = null;
//            String modelName = null;
//            boolean isStream = false;
//
//            try {
//                openAIRequest = JsonUtil.toObject(requestBody, GeneralOpenAIRequest.class);
//                if (openAIRequest != null) {
//                    modelName = openAIRequest.getModel();
//                    isStream = openAIRequest.isStream();
//                }
//            } catch (Exception e) {
//                log.warn("[{}] Failed to parse request body: {}", requestId, e.getMessage());
//            }
//
//            logRecord.setModelName(modelName);
//            logRecord.setIsStream(isStream);
//
//            if (!isModelAllowedByToken(
//                    (Boolean) request.getAttribute("token_model_limit_enabled"),
//                    (String) request.getAttribute("token_model_limit"),
//                    modelName)) {
//                sendError(response, HttpStatus.FORBIDDEN, "当前令牌不允许使用模型: " + modelName);
//                return;
//            }
//
//            Channel channel = channelSelector.selectChannel(modelName, tokenGroup);
//            if (channel == null) {
//                sendError(response, HttpStatus.NOT_FOUND, "没有找到适合模型的渠道: " + modelName);
//                return;
//            }
//
//            logRecord.setChannelId(channel.getId());
//            logRecord.setChannelName(channel.getName());
//
//            String upstreamModelName = channelSelector.getUpstreamModelName(channel, modelName);
//
//            RelayInfo info = new RelayInfo();
//            info.setApiType(ApiType.fromCode(channel.getType() != null ? channel.getType() : 1));
//            info.setRelayMode(relayMode);
//            info.setChannel(channel);
//            info.setModelName(modelName);
//            info.setUpstreamModelName(upstreamModelName);
//            info.setRequestId(requestId);
//            info.setRequestUrl(request.getRequestURL().toString());
//            info.setRequestPath(request.getRequestURI());
//            info.setRequestHeaders(extractHeaders(request));
//            info.setRequestBody(requestBody);
//            info.setStream(isStream);
//
//
//            log.info("[{}] Relay request: {} {} -> Channel: {}, Model: {}",
//                requestId, request.getMethod(), request.getRequestURI(),
//                channel.getName(), modelName);
//
//            User user = userService.getById(userId);
//            if (user.getQuota().compareTo(BigDecimal.ZERO) <0) {
//                sendMuxError(response, HttpStatus.PAYMENT_REQUIRED, "账户余额不足");
//            }
//
//            Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");
//
//            // 获取定价信息
//            Pricing pricing = billingService.getPricing(modelName);
//            if (pricing == null) {
//                sendError(response, HttpStatus.PAYMENT_REQUIRED, "模型需要配置定价");
//                logRecord.setQuota(BigDecimal.valueOf(-1));
//                logRecord.setContent("模型需要配置定价");
//                logService.recordLog(logRecord);
//                return;
//            }
//
//            // 计算预扣费配额
//            preConsumedQuota = BigDecimal.ZERO;
//            // 预扣费
//            if (!Boolean.TRUE.equals(unlimitedQuota)) {
//                TextQuotaSummary estimatedSummary = billingService.calculateTextQuotaSummary(pricing, estimatedUsage, BigDecimal.ONE);
//                preConsumedQuota = estimatedSummary.getQuota();
//                if (!billingService.checkUserAndTokenQuota(userId, tokenId, preConsumedQuota)) {
//                    sendError(response, HttpStatus.PAYMENT_REQUIRED, "账户配额不足");
//                    logRecord.setQuota(BigDecimal.valueOf(-1));
//                    logRecord.setContent("账户配额不足");
//                    logService.recordLog(logRecord);
//                    return;
//                }
//                preConsumedQuota = billingService.preConsume(userId, tokenId, preConsumedQuota, null);
//            }
//
//            ChannelAdaptor adaptor = AdaptorFactory.getAdaptor(channel);
//            adaptor.init(info);
//
//            Object convertedRequest = adaptor.convertOpenAIRequest(request, info, openAIRequest != null ? openAIRequest : requestBody);
//            Object upstreamResponse = adaptor.doRequest(request, response, info, convertedRequest);
//
//            log.info("[{}] doRequest completed, upstreamResponse: {}", requestId, upstreamResponse != null ? "not null" : "null");
//
//            if (upstreamResponse != null) {
//                String body = (String) adaptor.doResponse(request, response, info, upstreamResponse);
//                JSONObject jsonObject = JSONUtil.parseObj(body);
//                logRecord.setTaskId((String) jsonObject.get("task_id"));
//            }
//
//            long useTime = (System.currentTimeMillis() - startTime) / 1000;
//            logRecord.setUseTime((int) useTime);
//
//            // 获取实际 usage 信息
//            Usage actualUsage = info.getUsage();
//            log.info("[{}] After stream, info.getUsage(): {}", requestId, actualUsage != null ?
//                    "prompt=" + actualUsage.getPromptTokens() + ", completion=" + actualUsage.getCompletionTokens() : "null");
//
//            if (actualUsage == null) {
//                actualUsage = estimatedUsage;
//                log.info("[{}] Using estimated usage: prompt={}, completion={}", requestId,
//                        estimatedUsage.getPromptTokens(), estimatedUsage.getCompletionTokens());
//            }
//            logRecord.setPromptTokens(actualUsage.getPromptTokens());
//            logRecord.setCompletionTokens(actualUsage.getCompletionTokens());
//            log.info("[{}] Set logRecord tokens: prompt={}, completion={}", requestId,
//                    logRecord.getPromptTokens(), logRecord.getCompletionTokens());
//
//            // 计算实际配额和结算
//            BigDecimal actualQuota = BigDecimal.ZERO;
//            TextQuotaSummary actualSummary = null;
//            actualSummary = billingService.calculateTextQuotaSummary(pricing, actualUsage, BigDecimal.ONE);
//            actualQuota = actualSummary.getQuota();
//
//            // 后结算
//            billingService.settle(userId, tokenId, actualQuota, preConsumedQuota, null);
//
//            // 生成 other 信息
//            String otherInfo = JsonUtil.toJson(pricing);;
//            logRecord.setOther(otherInfo);
//            logRecord.setChannelId(channel.getId());
//            // 保存消费日志
//            logRecord.setQuota(actualQuota);
//            logService.recordConsumeLog(logRecord);
//
//            log.info("[{}] Request completed in {}ms, Quota: {}", requestId, useTime, actualQuota);
//
//        } catch (Exception e) {
//            log.error("[{}] Relay error: {}", requestId, e.getMessage(), e);
//            if (!response.isCommitted()) {
//                sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
//            }
//            logRecord.setContent("Error: " + e.getMessage());
//            logRecord.setQuota(BigDecimal.ZERO);
//
//            // 确保 token 字段有值（即使发生异常）
//            if (logRecord.getPromptTokens() == null) {
//                logRecord.setPromptTokens(0);
//            }
//            if (logRecord.getCompletionTokens() == null) {
//                logRecord.setCompletionTokens(0);
//            }
//
//            // 出错时退还预扣费
//            try {
//                Long userId = (Long) request.getAttribute("user_id");
//                Long tokenId = (Long) request.getAttribute("token_id");
//                Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");
//
//                if (!Boolean.TRUE.equals(unlimitedQuota) && preConsumedQuota.compareTo(BigDecimal.ZERO) > 0) {
//                    billingService.refund(userId, tokenId, preConsumedQuota, null);
//                }
//
//                logService.recordLog(logRecord);
//            } catch (Exception ex) {
//                log.error("Failed to save log or refund: {}", ex.getMessage());
//            }
//        }
//    }
//
//    static boolean isModelAllowedByToken(Boolean limitsEnabled, String modelLimits, String modelName) {
//        if (!Boolean.TRUE.equals(limitsEnabled)) {
//            return true;
//        }
//        if (modelName == null || modelName.isBlank() || modelLimits == null || modelLimits.isBlank()) {
//            return false;
//        }
//        return Arrays.stream(modelLimits.split(","))
//                .map(String::trim)
//                .anyMatch(limit -> limit.equals(modelName) || limit.equals("*"));
//    }
//
//    static boolean isTaskOwnedByUser(Log taskLog, Long currentUserId) {
//        return taskLog != null
//                && currentUserId != null
//                && taskLog.getUserId() != null
//                && currentUserId.equals(taskLog.getUserId().longValue());
//    }
//
//    /**
//     * 处理通用 relay 请求（GET/DELETE 等无请求体的请求）
//     */
//    protected void handleGenericRelay(HttpServletRequest request, HttpServletResponse response, RelayMode relayMode) {
//        long startTime = System.currentTimeMillis();
//        String requestId = TokenUtils.generateRequestId();
//        Log logRecord = new Log();
//        logRecord.setRequestId(requestId);
//        logRecord.setType(Constants.LOG_TYPE_CONSUME);
//        logRecord.setCreatedAt(new Date());
//
//        try {
//            Long userId = (Long) request.getAttribute("user_id");
//            Long tokenId = (Long) request.getAttribute("token_id");
//            String tokenName = (String) request.getAttribute("token_name");
//            String tokenGroup = (String) request.getAttribute("token_group");
//            String clientIp = TokenUtils.getClientIP(request);
//
//            if (userId == null) {
//                sendError(response, HttpStatus.UNAUTHORIZED, "未授权");
//                return;
//            }
//
//            logRecord.setUserId(userId.intValue());
//            logRecord.setTokenId(tokenId);
//            logRecord.setTokenName(tokenName);
//            logRecord.setGroup(tokenGroup);
//            logRecord.setIp(clientIp);
//
//            // 通用 relay 不需要模型名称，使用 relayMode 名称作为标识
//            String modelName = relayMode.getName();
//            logRecord.setModelName(modelName);
//            logRecord.setIsStream(false);
//
//            Channel channel = channelSelector.selectChannel(modelName, tokenGroup);
//            if (channel == null) {
//                // 如果没有找到特定模型的渠道，尝试使用第一个可用渠道
//                List<Channel> allChannels = channelService.getEnabledChannels();
//                if (allChannels.isEmpty()) {
//                    sendError(response, HttpStatus.NOT_FOUND, "没有找到可用的渠道");
//                    return;
//                }
//                channel = allChannels.get(0);
//            }
//
//            logRecord.setChannelId(channel.getId());
//            logRecord.setChannelName(channel.getName());
//
//            String upstreamModelName = channelSelector.getUpstreamModelName(channel, modelName);
//
//            RelayInfo info = new RelayInfo();
//            info.setApiType(ApiType.fromCode(channel.getType() != null ? channel.getType() : 1));
//            info.setRelayMode(relayMode);
//            info.setChannel(channel);
//            info.setModelName(modelName);
//            info.setUpstreamModelName(upstreamModelName);
//            info.setRequestId(requestId);
//            info.setRequestUrl(request.getRequestURL().toString());
//            info.setRequestPath(request.getRequestURI());
//            info.setRequestHeaders(extractHeaders(request));
//            info.setRequestBody("");
//            info.setStream(false);
//
//            log.info("[{}] Generic Relay request: {} {} -> Channel: {}",
//                requestId, request.getMethod(), request.getRequestURI(), channel.getName());
//
//            ChannelAdaptor adaptor = AdaptorFactory.getAdaptor(channel);
//            adaptor.init(info);
//
//            Object upstreamResponse = adaptor.doRequest(request, response, info, "");
//
//            if (upstreamResponse != null) {
//                adaptor.doResponse(request, response, info, upstreamResponse);
//            }
//
//            long useTime = (System.currentTimeMillis() - startTime) / 1000;
//            logRecord.setUseTime((int) useTime);
//            logRecord.setPromptTokens(0);
//            logRecord.setCompletionTokens(0);
//            logRecord.setQuota(BigDecimal.ZERO);
//            logRecord.setOther("{}");
//            logService.recordLog(logRecord);
//
//            log.info("[{}] Generic Relay request completed in {}ms", requestId, useTime);
//
//        } catch (Exception e) {
//            log.error("[{}] Generic Relay error: {}", requestId, e.getMessage(), e);
//            if (!response.isCommitted()) {
//                sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误");
//            }
//            logRecord.setContent("Error: " + e.getMessage());
//            logRecord.setQuota(BigDecimal.ZERO);
//            logService.recordLog(logRecord);
//        }
//    }
//
//    private Map extractHeaders(HttpServletRequest request) {
//        Map headers = new HashMap();
//        Enumeration headerNames = request.getHeaderNames();
//        while (headerNames.hasMoreElements()) {
//            String headerName = (String) headerNames.nextElement();
//            headers.put(headerName, request.getHeader(headerName));
//        }
//        return headers;
//    }
//
//    private void sendError(HttpServletResponse response, HttpStatus status, String message) {
//        try {
//            response.setStatus(status.value());
//            response.setContentType("application/json; charset=UTF-8");
//            Map error = new HashMap();
//            Map errorDetail = new HashMap();
//            errorDetail.put("message", message);
//            error.put("error", errorDetail);
//            response.getWriter().write(JsonUtil.toJson(error));
//        } catch (Exception e) {
//            log.error("Failed to send error response: {}", e.getMessage());
//        }
//    }
//
//
//
//
//    private void appendRequestPath(HttpServletRequest request, RelayInfo relayInfo, Map<String, Object> other) {
//        if (other == null) {
//            return;
//        }
//        if (request != null && request.getRequestURI() != null && !request.getRequestURI().isEmpty()) {
//            other.put("request_path", request.getRequestURI());
//            return;
//        }
//        if (relayInfo != null && relayInfo.getRequestPath() != null && !relayInfo.getRequestPath().isEmpty()) {
//            String path = relayInfo.getRequestPath();
//            int idx = path.indexOf('?');
//            if (idx != -1) {
//                path = path.substring(0, idx);
//            }
//            other.put("request_path", path);
//        }
//    }
//}
