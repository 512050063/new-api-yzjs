package com.newapi.yzjs.controller;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.newapi.util.TokenUtils;
import com.newapi.yzjs.constant.Constants;
import com.newapi.yzjs.dto.openai.GeneralOpenAIRequest;
import com.newapi.yzjs.dto.openai.Usage;
import com.newapi.yzjs.entity.Channel;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.BillingBreakdown;
import com.newapi.yzjs.entity.dto.BillingDetailItem;
import com.newapi.yzjs.entity.dto.OpenAIModelsResponse;
import com.newapi.yzjs.entity.dto.PricingContext;
import com.newapi.yzjs.enums.ModelCategoryEnum;
import com.newapi.yzjs.relay.channel.AdaptorFactory;
import com.newapi.yzjs.relay.channel.ChannelAdaptor;
import com.newapi.yzjs.relay.channel.ChannelRuntimeState;
import com.newapi.yzjs.relay.channel.ChannelRuntimeStateManager;
import com.newapi.yzjs.relay.channel.ChannelSelector;
import com.newapi.yzjs.relay.common.MultipartFormData;
import com.newapi.yzjs.relay.common.RelayInfo;
import com.newapi.yzjs.relay.constant.ApiType;
import com.newapi.yzjs.relay.constant.RelayMode;
import com.newapi.yzjs.service.IBillingService;
import com.newapi.yzjs.service.IChannelService;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.ITieredBillingService;
import com.newapi.yzjs.service.IUserService;
import com.newapi.yzjs.util.JsonUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
@RestController
@RequestMapping()
@RequiredArgsConstructor
public class RelayNewController {

    private final ChannelSelector channelSelector;
    private final ChannelRuntimeStateManager runtimeStateManager;
    private final IChannelService channelService;
    private final IUserService userService;
    private final ITieredBillingService tieredBillingService;
    private final IBillingService billingService;
    private final ILogService logService;
    private final com.newapi.yzjs.service.ITaskPluginService taskPluginService;
    private final java.util.List<com.newapi.yzjs.task.adapter.TaskPluginAdapter> taskPluginAdapters;
    private final com.newapi.yzjs.task.adapter.MediaParamsNormalizer mediaParamsNormalizer;

    // ==================== Chat APIs ====================

    @PostMapping("/v1/chat/completions")
    public void relayChatCompletions(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.CHAT_COMPLETIONS);
    }

    @PostMapping("/v1/completions")
    public void relayCompletions(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.COMPLETIONS);
    }

    @PostMapping("/v1/messages")
    public void relayClaudeMessages(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.CLAUDE_MESSAGES);
    }

    @PostMapping("/v1/responses")
    public void relayResponses(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.RESPONSES);
    }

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

    // ==================== Embeddings APIs ====================

    @PostMapping("/v1/embeddings")
    public void relayEmbeddings(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.EMBEDDINGS);
    }

    @PostMapping("/v1beta/models/{model}:embedContent")
    public void relayGeminiEmbedContent(HttpServletRequest request, HttpServletResponse response,
                                        @PathVariable String model) {
        handleRelay(request, response, RelayMode.GEMINI_EMBED);
    }

    // ==================== Images APIs ====================

    @PostMapping("/v1/images/generations")
    public void relayImagesGenerations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.IMAGES_GENERATIONS);
    }

    @PostMapping("/v1/images/edits")
    public void relayImagesEdits(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.IMAGES_EDITS);
    }

    @PostMapping("/v1beta/models/{model}:predict")
    public void relayGeminiPredict(HttpServletRequest request, HttpServletResponse response,
                                   @PathVariable String model) {
        handleRelay(request, response, RelayMode.GEMINI_PREDICT);
    }

    // ==================== Audio APIs ====================

    @PostMapping("/v1/audio/speech")
    public void relayAudioSpeech(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.AUDIO_SPEECH);
    }

    @PostMapping("/v1/audio/transcriptions")
    public void relayAudioTranscriptions(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.AUDIO_TRANSCRIPTIONS);
    }

    @PostMapping("/v1/audio/translations")
    public void relayAudioTranslations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.AUDIO_TRANSLATIONS);
    }

    // ==================== Video APIs ====================

    @PostMapping("/v1/video/generations")
    public void relayVideoGenerations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.VIDEO_GENERATIONS);
    }

    @PostMapping("/v1/videos/generations")
    public void relayVideosGenerations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.VIDEOS_GENERATIONS_PLURAL);
    }

    @PostMapping("/v1/videos")
    public void relayVideos(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.VIDEOS);
    }

    @GetMapping("/v1/video/generations/{task_id}")
    public void getVideoGenerations(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
                                    @PathVariable String task_id) throws IOException {
        LambdaQueryWrapper<Log> logQueryWrapper = new LambdaQueryWrapper<>();
        logQueryWrapper.eq(Log::getTaskId, task_id);
        Log resultLog = logService.getOne(logQueryWrapper);
        Long currentUserId = (Long) httpRequest.getAttribute("user_id");
        if (currentUserId == null) {
            sendError(httpResponse, HttpStatus.UNAUTHORIZED, "Unauthorized");
            return;
        }
        if (!isTaskOwnedByUser(resultLog, currentUserId)) {
            sendError(httpResponse, HttpStatus.NOT_FOUND, "Task not found");
            return;
        }
        Channel channel = channelService.getChannelByIdWithKey(resultLog.getChannelId());
        if (channel == null) {
            sendError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "Channel not found");
            return;
        }
        OkHttpClient client = new OkHttpClient();
        httpResponse.setContentType("application/json;charset=UTF-8");
        httpResponse.setCharacterEncoding("UTF-8");
        String path = httpRequest.getRequestURI().replace("/token-api", "");
        String baseUrl = channel.getBaseUrl();
        Request req = new Request.Builder()
                .url(baseUrl + path)
                .addHeader("Authorization", "Bearer " + channel.getKey())
                .build();
        try (Response resp = client.newCall(req).execute()) {
            httpResponse.getWriter().write(resp.body().string());
        } catch (IOException e) {
            httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            httpResponse.getWriter().write("{\"error\":\"Upstream request failed: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @PostMapping("/jimeng/")
    public void relayJimeng(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.JIMENG);
    }

    @PostMapping("/kling/")
    public void relayKling(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.KLING);
    }

    // ==================== MUX Multimodal Video APIs ====================

    @PostMapping("/v3/contents/generations/tasks")
    public void relayMuxCreateTask(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.MUX_CREATE);
    }

    @GetMapping("/v3/contents/generations/tasks/{task_id}")
    public void getMuxTaskStatus(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
                                 @PathVariable String task_id) throws IOException {
        LambdaQueryWrapper<Log> logQueryWrapper = new LambdaQueryWrapper<>();
        logQueryWrapper.eq(Log::getTaskId, task_id);
        Log resultLog = logService.getOne(logQueryWrapper);
        Long currentUserId = (Long) httpRequest.getAttribute("user_id");
        if (currentUserId == null) {
            sendError(httpResponse, HttpStatus.UNAUTHORIZED, "Unauthorized");
            return;
        }
        if (!isTaskOwnedByUser(resultLog, currentUserId)) {
            sendError(httpResponse, HttpStatus.NOT_FOUND, "Task not found");
            return;
        }
        Channel channel = channelService.getChannelByIdWithKey(resultLog.getChannelId());
        if (channel == null) {
            sendError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "Channel not found");
            return;
        }
        OkHttpClient client = new OkHttpClient();
        httpResponse.setContentType("application/json;charset=UTF-8");
        httpResponse.setCharacterEncoding("UTF-8");
        String path = httpRequest.getRequestURI().replace("/token-api", "");
        String baseUrl = channel.getBaseUrl();
        String queryString = httpRequest.getQueryString();
        String url = baseUrl + path + (queryString != null ? "?" + queryString : "");
        Request req = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + channel.getKey())
                .build();
        try (Response resp = client.newCall(req).execute()) {
            httpResponse.getWriter().write(resp.body().string());
        } catch (IOException e) {
            httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            httpResponse.getWriter().write("{\"error\":\"Upstream request failed: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    @GetMapping("/v3/contents/generations/tasks/{task_id}/result")
    public void getMuxTaskResult(HttpServletRequest httpRequest, HttpServletResponse httpResponse,
                                 @PathVariable String task_id) throws IOException {
        LambdaQueryWrapper<Log> logQueryWrapper = new LambdaQueryWrapper<>();
        logQueryWrapper.eq(Log::getTaskId, task_id);
        Log resultLog = logService.getOne(logQueryWrapper);
        Long currentUserId = (Long) httpRequest.getAttribute("user_id");
        if (currentUserId == null) {
            sendError(httpResponse, HttpStatus.UNAUTHORIZED, "Unauthorized");
            return;
        }
        if (!isTaskOwnedByUser(resultLog, currentUserId)) {
            sendError(httpResponse, HttpStatus.NOT_FOUND, "Task not found");
            return;
        }
        Channel channel = channelService.getChannelByIdWithKey(resultLog.getChannelId());
        if (channel == null) {
            sendError(httpResponse, HttpStatus.INTERNAL_SERVER_ERROR, "Channel not found");
            return;
        }
        OkHttpClient client = new OkHttpClient();
        String path = httpRequest.getRequestURI().replace("/token-api", "");
        String baseUrl = channel.getBaseUrl();
        String queryString = httpRequest.getQueryString();
        String url = baseUrl + path + (queryString != null ? "?" + queryString : "");
        Request req = new Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer " + channel.getKey())
                .build();
        try (Response resp = client.newCall(req).execute()) {
            String ct = resp.header("Content-Type");
            if (ct != null) {
                httpResponse.setContentType(ct);
            }
            byte[] bytes = resp.body().bytes();
            httpResponse.getOutputStream().write(bytes);
        } catch (IOException e) {
            httpResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            httpResponse.setContentType("application/json;charset=UTF-8");
            httpResponse.getWriter().write("{\"error\":\"Upstream request failed: " + e.getMessage() + "\"}");
            e.printStackTrace();
        }
    }

    // ==================== Models APIs ====================

    @GetMapping("/v1/models")
    public void listModels(HttpServletRequest request, HttpServletResponse response) {
        try {
            response.setStatus(HttpStatus.OK.value());
            response.setContentType("application/json; charset=UTF-8");

            List<String> enabledModels = channelService.getEnabledModels();
            List<OpenAIModelsResponse.OpenAIModel> modelList = new ArrayList<>();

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

    @GetMapping("/v1beta/models")
    public void listGeminiModels(HttpServletRequest request, HttpServletResponse response) {
        try {
            response.setStatus(HttpStatus.OK.value());
            response.setContentType("application/json; charset=UTF-8");

            Map<String, Object> modelsResponse = new HashMap<>();
            List<Map<String, Object>> models = new ArrayList<>();

            List<String> enabledModels = channelService.getEnabledModels();
            for (String modelName : enabledModels) {
                Map<String, Object> model = new HashMap<>();
                model.put("name", modelName);
                model.put("version", "001");
                model.put("displayName", modelName);
                model.put("description", "AI Model");
                model.put("inputTokenLimit", 30720);
                model.put("outputTokenLimit", 2048);
                model.put("supportedGenerationMethods", Arrays.asList("generateContent", "countTokens"));
                models.add(model);
            }

            modelsResponse.put("models", models);
            response.getWriter().write(JsonUtil.toJson(modelsResponse));
        } catch (Exception e) {
            log.error("Failed to list Gemini models", e);
            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "Failed to list models");
        }
    }

    // ==================== Other APIs ====================

    @PostMapping("/v1/moderations")
    public void relayModerations(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.MODERATIONS);
    }

    @PostMapping("/v1/rerank")
    public void relayRerank(HttpServletRequest request, HttpServletResponse response) {
        handleRelay(request, response, RelayMode.RERANK);
    }

    // ==================== Realtime & Unimplemented Placeholder APIs ====================

    @GetMapping("/v1/realtime")
    public void realtimePlaceholder(HttpServletResponse response) {
        sendNotImplemented(response, "Realtime API (WebSocket) is not implemented in this version.");
    }

    @GetMapping("/v1/files")
    public void listFilesNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Files list API is not implemented.");
    }
    @PostMapping("/v1/files")
    public void uploadFileNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "File upload API is not implemented.");
    }
    @GetMapping("/v1/files/{file_id}")
    public void retrieveFileNotImpl(HttpServletResponse response, @PathVariable String file_id) {
        sendNotImplemented(response, "File retrieve API is not implemented.");
    }
    @DeleteMapping("/v1/files/{file_id}")
    public void deleteFileNotImpl(HttpServletResponse response, @PathVariable String file_id) {
        sendNotImplemented(response, "File delete API is not implemented.");
    }
    @GetMapping("/v1/files/{file_id}/content")
    public void fileContentNotImpl(HttpServletResponse response, @PathVariable String file_id) {
        sendNotImplemented(response, "File content API is not implemented.");
    }

    @PostMapping("/v1/assistants")
    public void createAssistantNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Assistants API is not implemented.");
    }
    @GetMapping("/v1/assistants")
    public void listAssistantsNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Assistants list API is not implemented.");
    }

    @PostMapping("/v1/threads")
    public void createThreadNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Threads create API is not implemented.");
    }
    @GetMapping("/v1/threads/{thread_id}")
    public void retrieveThreadNotImpl(HttpServletResponse response, @PathVariable String thread_id) {
        sendNotImplemented(response, "Thread retrieve API is not implemented.");
    }

    @PostMapping("/v1/batches")
    public void createBatchNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Batches create API is not implemented.");
    }
    @GetMapping("/v1/batches")
    public void listBatchesNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Batches list API is not implemented.");
    }
    @GetMapping("/v1/batches/{batch_id}")
    public void retrieveBatchNotImpl(HttpServletResponse response, @PathVariable String batch_id) {
        sendNotImplemented(response, "Batch retrieve API is not implemented.");
    }
    @PostMapping("/v1/batches/{batch_id}/cancel")
    public void cancelBatchNotImpl(HttpServletResponse response, @PathVariable String batch_id) {
        sendNotImplemented(response, "Batch cancel API is not implemented.");
    }

    @PostMapping("/v1/fine_tuning/jobs")
    public void createFineTuningNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Fine-tuning jobs create API is not implemented.");
    }
    @GetMapping("/v1/fine_tuning/jobs")
    public void listFineTuningNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Fine-tuning jobs list API is not implemented.");
    }
    @GetMapping("/v1/fine_tuning/jobs/{job_id}")
    public void retrieveFineTuningNotImpl(HttpServletResponse response, @PathVariable String job_id) {
        sendNotImplemented(response, "Fine-tuning job retrieve API is not implemented.");
    }
    @PostMapping("/v1/fine_tuning/jobs/{job_id}/cancel")
    public void cancelFineTuningNotImpl(HttpServletResponse response, @PathVariable String job_id) {
        sendNotImplemented(response, "Fine-tuning job cancel API is not implemented.");
    }
    @GetMapping("/v1/fine_tuning/jobs/{job_id}/events")
    public void fineTuningEventsNotImpl(HttpServletResponse response, @PathVariable String job_id) {
        sendNotImplemented(response, "Fine-tuning events list API is not implemented.");
    }

    @PostMapping("/v1/uploads")
    public void createUploadNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Uploads create API is not implemented.");
    }
    @PostMapping("/v1/uploads/{upload_id}/parts")
    public void addUploadPartNotImpl(HttpServletResponse response, @PathVariable String upload_id) {
        sendNotImplemented(response, "Upload add-part API is not implemented.");
    }
    @PostMapping("/v1/uploads/{upload_id}/complete")
    public void completeUploadNotImpl(HttpServletResponse response, @PathVariable String upload_id) {
        sendNotImplemented(response, "Upload complete API is not implemented.");
    }
    @PostMapping("/v1/uploads/{upload_id}/cancel")
    public void cancelUploadNotImpl(HttpServletResponse response, @PathVariable String upload_id) {
        sendNotImplemented(response, "Upload cancel API is not implemented.");
    }

    @PostMapping("/v1/threads/{thread_id}/messages")
    public void createMessageNotImpl(HttpServletResponse response, @PathVariable String thread_id) {
        sendNotImplemented(response, "Messages create API is not implemented.");
    }
    @GetMapping("/v1/threads/{thread_id}/messages")
    public void listMessagesNotImpl(HttpServletResponse response, @PathVariable String thread_id) {
        sendNotImplemented(response, "Messages list API is not implemented.");
    }
    @GetMapping("/v1/threads/{thread_id}/messages/{message_id}")
    public void retrieveMessageNotImpl(HttpServletResponse response,
                                       @PathVariable String thread_id,
                                       @PathVariable String message_id) {
        sendNotImplemented(response, "Message retrieve API is not implemented.");
    }
    @PostMapping("/v1/threads/{thread_id}/messages/{message_id}")
    public void modifyMessageNotImpl(HttpServletResponse response,
                                     @PathVariable String thread_id,
                                     @PathVariable String message_id) {
        sendNotImplemented(response, "Message modify API is not implemented.");
    }
    @DeleteMapping("/v1/threads/{thread_id}/messages/{message_id}")
    public void deleteMessageNotImpl(HttpServletResponse response,
                                     @PathVariable String thread_id,
                                     @PathVariable String message_id) {
        sendNotImplemented(response, "Message delete API is not implemented.");
    }

    @PostMapping("/v1/threads/{thread_id}/runs")
    public void createRunNotImpl(HttpServletResponse response, @PathVariable String thread_id) {
        sendNotImplemented(response, "Runs create API is not implemented.");
    }
    @GetMapping("/v1/threads/{thread_id}/runs")
    public void listRunsNotImpl(HttpServletResponse response, @PathVariable String thread_id) {
        sendNotImplemented(response, "Runs list API is not implemented.");
    }
    @GetMapping("/v1/threads/{thread_id}/runs/{run_id}")
    public void retrieveRunNotImpl(HttpServletResponse response,
                                   @PathVariable String thread_id,
                                   @PathVariable String run_id) {
        sendNotImplemented(response, "Run retrieve API is not implemented.");
    }
    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}")
    public void modifyRunNotImpl(HttpServletResponse response,
                                 @PathVariable String thread_id,
                                 @PathVariable String run_id) {
        sendNotImplemented(response, "Run modify API is not implemented.");
    }
    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}/cancel")
    public void cancelRunNotImpl(HttpServletResponse response,
                                 @PathVariable String thread_id,
                                 @PathVariable String run_id) {
        sendNotImplemented(response, "Run cancel API is not implemented.");
    }
    @PostMapping("/v1/threads/{thread_id}/runs/{run_id}/submit_tool_outputs")
    public void submitToolOutputsRunNotImpl(HttpServletResponse response,
                                            @PathVariable String thread_id,
                                            @PathVariable String run_id) {
        sendNotImplemented(response, "Run submit-tool-outputs API is not implemented.");
    }

    @PostMapping("/v1/vector_stores")
    public void createVectorStoreNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Vector stores create API is not implemented.");
    }
    @GetMapping("/v1/vector_stores")
    public void listVectorStoresNotImpl(HttpServletResponse response) {
        sendNotImplemented(response, "Vector stores list API is not implemented.");
    }
    @GetMapping("/v1/vector_stores/{vector_store_id}")
    public void retrieveVectorStoreNotImpl(HttpServletResponse response,
                                           @PathVariable String vector_store_id) {
        sendNotImplemented(response, "Vector store retrieve API is not implemented.");
    }
    @PostMapping("/v1/vector_stores/{vector_store_id}")
    public void modifyVectorStoreNotImpl(HttpServletResponse response,
                                         @PathVariable String vector_store_id) {
        sendNotImplemented(response, "Vector store modify API is not implemented.");
    }
    @DeleteMapping("/v1/vector_stores/{vector_store_id}")
    public void deleteVectorStoreNotImpl(HttpServletResponse response,
                                         @PathVariable String vector_store_id) {
        sendNotImplemented(response, "Vector store delete API is not implemented.");
    }

    // ==================== Core Handler ====================

    protected void handleRelay(HttpServletRequest request, HttpServletResponse response, RelayMode relayMode) {
        long startTime = System.currentTimeMillis();
        String requestId = TokenUtils.generateRequestId();
        Log logRecord = new Log();
        logRecord.setRequestId(requestId);
        logRecord.setType(Constants.LOG_TYPE_CONSUME);
        logRecord.setCreatedAt(new Date());

        BigDecimal preConsumedQuota = BigDecimal.ZERO;
        Usage estimatedUsage = buildEstimatedUsage();
        Channel selectedChannel = null;
        ChannelRuntimeState selectedRuntimeState = null;

        try {
            Long userId = (Long) request.getAttribute("user_id");
            Long tokenId = (Long) request.getAttribute("token_id");
            String tokenName = (String) request.getAttribute("token_name");
            String tokenGroup = (String) request.getAttribute("token_group");
            String clientIp = TokenUtils.getClientIP(request);

            if (userId == null) {
                sendError(response, HttpStatus.UNAUTHORIZED, "令牌配额已用尽");
                return;
            }

            logRecord.setUserId(userId.intValue());
            logRecord.setTokenId(tokenId);
            logRecord.setTokenName(tokenName);
            logRecord.setGroup(tokenGroup);
            logRecord.setIp(clientIp);

            request.setCharacterEncoding("UTF-8");
            String requestBody;
            GeneralOpenAIRequest openAIRequest = null;
            String modelName = null;
            boolean isStream = false;
            MultipartFormData multipartFormData = null;

            if (isMultipartRequest(request)) {
                multipartFormData = readMultipartFormData(request);
                requestBody = buildMultipartBillingJson(multipartFormData);
            } else {
                requestBody = request.getReader().lines().reduce("", (acc, line) -> acc + line);
            }

            try {
                openAIRequest = JsonUtil.toObject(requestBody, GeneralOpenAIRequest.class);
                if (openAIRequest != null) {
                    modelName = openAIRequest.getModel();
                    isStream = openAIRequest.isStream();
                }
            } catch (Exception e) {
                log.warn("[{}] Failed to parse request body: {}", requestId, e.getMessage());
            }

            String rawModel = extractStringField(requestBody, "model");
            if ((modelName == null || modelName.isEmpty()) && rawModel != null && !rawModel.isEmpty()) {
                modelName = rawModel;
            }

            if (isRawPassthroughMode(relayMode) && !isStream) {
                Boolean rawStream = extractBooleanField(requestBody, "stream");
                if (Boolean.TRUE.equals(rawStream)) {
                    isStream = true;
                }
            }

            if (modelName == null || modelName.isEmpty()) {
                modelName = extractModelNameFromPath(request, relayMode);
            }

            logRecord.setModelName(modelName);
            logRecord.setIsStream(isStream);

            if (!isModelAllowedByToken(
                    (Boolean) request.getAttribute("token_model_limit_enabled"),
                    (String) request.getAttribute("token_model_limit"),
                    modelName)) {
                sendError(response, HttpStatus.FORBIDDEN, "该模型不适用于此令牌: " + modelName);
                return;
            }

            // 跨渠道重试（F5）：按优先级遍历候选渠道，跳过 QPS 超限的渠道
            Channel channel = null;
            ChannelRuntimeState runtimeState = null;
            boolean allQpsLimited = false;
            java.util.List<Channel> candidates = channelSelector.selectCandidateChannels(modelName, tokenGroup);
            if (candidates != null && !candidates.isEmpty()) {
                for (Channel candidate : candidates) {
                    ChannelRuntimeState state = runtimeStateManager.getOrCreate(candidate.getId());
                    int limit = channelSelector.getChannelQpsLimit(candidate);
                    if (state != null && !state.tryAcquireQps(limit)) {
                        log.warn("[{}] Channel {} QPS limited (limit={}), trying next channel",
                                requestId, candidate.getId(), limit);
                        continue;
                    }
                    channel = candidate;
                    runtimeState = state;
                    break;
                }
                allQpsLimited = channel == null;
            }
            selectedChannel = channel;
            selectedRuntimeState = runtimeState;
            if (channel == null) {
                String msg = allQpsLimited ? "所有渠道限流，请稍后重试" : "未找到合适的渠道: " + modelName;
                HttpStatus status = allQpsLimited ? HttpStatus.TOO_MANY_REQUESTS : HttpStatus.NOT_FOUND;
                log.warn("[{}] {}", requestId, msg);
                sendError(response, status, msg);
                logRecord.setQuota(BigDecimal.ZERO);
                logRecord.setContent(msg);
                logRecord.setCallStatus("FAILED");
                logService.recordLog(logRecord);
                return;
            }

            logRecord.setChannelId(channel.getId());
            logRecord.setChannelName(channel.getName());

            // 任务型媒体模型：若该模型属于任务插件且命中其绑定渠道，交给插件链路处理（异步任务语义）
            if (isTaskMediaMode(relayMode) && taskPluginAdapters != null) {
                com.newapi.yzjs.entity.TaskPlugin plugin = findPluginForModel(modelName, channel);
                if (plugin != null) {
                    handleTaskPluginRelay(request, response, plugin, modelName, requestBody, userId, tokenId, logRecord);
                    return;
                }
            }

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
            info.setRequestBody(requestBody);
            info.setMultipartFormData(multipartFormData);
            info.setStream(isStream);

            log.info("[{}] Relay request: {} {} -> Channel: {}, Model: {}",
                    requestId, request.getMethod(), request.getRequestURI(),
                    channel.getName(), modelName);

            User user = userService.getById(userId);
            if (user.getQuota().compareTo(BigDecimal.ZERO) < 0) {
                sendError(response, HttpStatus.PAYMENT_REQUIRED, "余额不足");
                return;
            }

//            Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");
            ModelCategoryEnum modelCategory = resolveModelCategory(relayMode);


            PricingContext preEstimateContext = buildPreEstimateContext(estimatedUsage, modelCategory, openAIRequest);
            // MUX_CREATE: inject duration/resolution from raw request body
            if (RelayMode.MUX_CREATE == relayMode) {
                Object[] muxParams = parseMuxBillingParams(requestBody);
                Long duration = (Long) muxParams[0];
                String resolution = (String) muxParams[1];
                if (duration != null) {
                    preEstimateContext.setVideoSeconds(duration);
                }
                if (resolution != null) {
                    preEstimateContext.setResolution(resolution);
                    int[] dims = parseResolutionDims(resolution);
                    if (dims[0] > 0) preEstimateContext.setVideoWidth(dims[0]);
                    if (dims[1] > 0) preEstimateContext.setVideoHeight(dims[1]);
                }
            }
            // VISION_IMAGE: fallback inject n/size from raw request body + log
            if (isVisionImageMode(relayMode)) {
                if (preEstimateContext.getOutputImageCount() == null) {
                    Object[] imgParams = parseImagesBillingParams(requestBody);
                    Long bodyN = (Long) imgParams[0];
                    String bodySize = (String) imgParams[1];
                    if (bodyN != null) {
                        preEstimateContext.setOutputImageCount(bodyN);
                    } else {
                        preEstimateContext.setOutputImageCount(1L);
                    }
                    if (bodySize != null) {
                        int[] dims = parseImageSizeDims(bodySize);
                        preEstimateContext.setImageWidth(dims[0]);
                        preEstimateContext.setImageHeight(dims[1]);
                    }
                }
                Long nVal = preEstimateContext.getOutputImageCount();
                Integer w = preEstimateContext.getImageWidth();
                Integer h = preEstimateContext.getImageHeight();
                String nStr = nVal != null ? nVal.toString() : "n/a";
                String wStr = (w != null && w > 0) ? w.toString() : "n/a";
                String hStr = (h != null && h > 0) ? h.toString() : "n/a";
                log.info("[{}] ImageGenBillingParams|n={}|size={}x{}|preEstimate=true", requestId, nStr, wStr, hStr);
            }
            // VOICE: inject audio billing params (TTS input tokens + estimated output seconds)
            if (modelCategory == ModelCategoryEnum.VOICE) {
                Object[] audioParams = parseAudioBillingParams(requestBody, multipartFormData, relayMode);
                Long audioInputTokens = (Long) audioParams[0];
                Long audioMaxSeconds = (Long) audioParams[1];
                if (audioInputTokens != null && audioInputTokens > 0) {
                    preEstimateContext.setInputTokens(audioInputTokens);
                }
                if (audioMaxSeconds != null && audioMaxSeconds > 0) {
                    preEstimateContext.setMaxOutputSeconds(audioMaxSeconds);
                }
                log.info("[{}] AudioBillingParams|inputTokens={}|maxOutputSeconds={}|preEstimate=true",
                        requestId, audioInputTokens, audioMaxSeconds);
            }
            BigDecimal tieredPreCost = tieredBillingService.calculatePreEstimateCost(modelName,  preEstimateContext);

            if (tieredPreCost == null) {
                sendError(response, HttpStatus.PAYMENT_REQUIRED, "模型 " + modelName + " 未配置阶梯定价，请先在后台配置");
                logRecord.setQuota(BigDecimal.ZERO);
                logRecord.setContent("模型未配置阶梯定价: " + modelName);
                logRecord.setCallStatus("FAILED");
                logService.recordLog(logRecord);
                return;
            }

            preConsumedQuota = tieredPreCost;

            if (!billingService.checkUserAndTokenQuota(userId, tokenId, preConsumedQuota)) {
                sendError(response, HttpStatus.PAYMENT_REQUIRED, "配额不足");
                logRecord.setQuota(BigDecimal.ZERO);
                logRecord.setContent("配额不足");
                logRecord.setCallStatus("FAILED");
                logService.recordLog(logRecord);
                return;
            }
            preConsumedQuota = billingService.preConsume(userId, tokenId, preConsumedQuota, null);

            ChannelAdaptor adaptor = AdaptorFactory.getAdaptor(channel);
            adaptor.init(info);

            Object thirdParam;
            if (isRawPassthroughMode(relayMode)) {
                String requestBodyToUse = RelayMode.MUX_CREATE == relayMode
                        ? mediaParamsNormalizer.normalizeForMux(requestBody) : requestBody;
                if (upstreamModelName != null) {
                    try {
                        String originalModel = JSONUtil.parseObj(requestBody).getStr("model");
                        if (!upstreamModelName.equals(originalModel)) {
                            JSONObject jsonObj = JSONUtil.parseObj(requestBody);
                            jsonObj.set("model", upstreamModelName);
                            requestBodyToUse = jsonObj.toString();
                        }
                    } catch (Exception e) {
                        log.warn("[{}] Failed to replace model in request body, using original: {}", requestId, e.getMessage());
                    }
                }
                thirdParam = requestBodyToUse;
            } else {
                thirdParam = openAIRequest != null ? openAIRequest : requestBody;
            }
            Object convertedRequest = adaptor.convertOpenAIRequest(request, info, thirdParam);
            Object upstreamResponse = adaptor.doRequest(request, response, info, convertedRequest);

            log.info("[{}] doRequest completed, upstreamResponse: {}", requestId, upstreamResponse != null ? "not null" : "null");

            if (upstreamResponse != null) {
                String body = (String) adaptor.doResponse(request, response, info, upstreamResponse);
                JSONObject jsonObject = JSONUtil.parseObj(body);
                logRecord.setTaskId((String) jsonObject.get("task_id"));
            }

            long useTime = (System.currentTimeMillis() - startTime) / 1000;
            logRecord.setUseTime((int) useTime);

            Usage actualUsage = info.getUsage();
            log.info("[{}] After stream, info.getUsage(): {}", requestId, actualUsage != null ?
                    "prompt=" + actualUsage.getPromptTokens() + ", completion=" + actualUsage.getCompletionTokens() : "null");

            if (actualUsage == null) {
                actualUsage = estimatedUsage;
                log.info("[{}] Using estimated usage: prompt={}, completion={}", requestId,
                        estimatedUsage.getPromptTokens(), estimatedUsage.getCompletionTokens());
            }
            logRecord.setPromptTokens(actualUsage.getPromptTokens());
            logRecord.setCompletionTokens(actualUsage.getCompletionTokens());
            logRecord.setCacheReadTokens(extractCacheReadTokens(actualUsage));
            log.info("[{}] Set logRecord tokens: prompt={}, completion={}", requestId,
                    logRecord.getPromptTokens(), logRecord.getCompletionTokens());

            BigDecimal actualQuota = BigDecimal.ZERO;

            PricingContext actualContext = buildActualContext(actualUsage, modelCategory);
            if (RelayMode.MUX_CREATE == relayMode) {
                Object[] muxParams = parseMuxBillingParams(requestBody);
                Long duration = (Long) muxParams[0];
                String resolution = (String) muxParams[1];
                if (duration != null) {
                    actualContext.setVideoSeconds(duration);
                }
                if (resolution != null) {
                    actualContext.setResolution(resolution);
                    int[] dims = parseResolutionDims(resolution);
                    if (dims[0] > 0) actualContext.setVideoWidth(dims[0]);
                    if (dims[1] > 0) actualContext.setVideoHeight(dims[1]);
                }
            }
            if (isVisionImageMode(relayMode)) {
                Object[] imgParams = parseImagesBillingParams(requestBody);
                Long bodyN = (Long) imgParams[0];
                String bodySize = (String) imgParams[1];
                if (bodyN != null) {
                    actualContext.setOutputImageCount(bodyN);
                } else {
                    actualContext.setOutputImageCount(1L);
                }
                if (bodySize != null) {
                    int[] dims = parseImageSizeDims(bodySize);
                    actualContext.setImageWidth(dims[0]);
                    actualContext.setImageHeight(dims[1]);
                }
                Long nVal = actualContext.getOutputImageCount();
                Integer w = actualContext.getImageWidth();
                Integer h = actualContext.getImageHeight();
                String nStr = nVal != null ? nVal.toString() : "n/a";
                String wStr = (w != null && w > 0) ? w.toString() : "n/a";
                String hStr = (h != null && h > 0) ? h.toString() : "n/a";
                log.info("[{}] ImageGenBillingParams|n={}|size={}x{}|preEstimate=false", requestId, nStr, wStr, hStr);
            }
            // VOICE: inject actual audio billing params (same estimate as pre-estimate, upstream returns no usage)
            if (modelCategory == ModelCategoryEnum.VOICE) {
                Object[] audioParams = parseAudioBillingParams(requestBody, multipartFormData, relayMode);
                Long audioInputTokens = (Long) audioParams[0];
                Long audioSeconds = (Long) audioParams[1];
                if (audioInputTokens != null && audioInputTokens > 0) {
                    actualContext.setInputTokens(audioInputTokens);
                }
                if (audioSeconds != null && audioSeconds > 0) {
                    actualContext.setOutputSeconds(audioSeconds);
                }
                log.info("[{}] AudioBillingParams|inputTokens={}|outputSeconds={}|preEstimate=false",
                        requestId, audioInputTokens, audioSeconds);
            }
            BillingBreakdown billingBreakdown = tieredBillingService.calculateActualCostDetail(modelName, null, actualContext);

            BigDecimal breakdownTotal = (billingBreakdown != null) ? billingBreakdown.getTotalCost() : null;

            if (breakdownTotal != null) {
                actualQuota = breakdownTotal;
            } else {
                log.warn("[{}] Tiered billing actual calculate returned null, using pre-consumed quota as fallback: {}", requestId, modelName);
                actualQuota = preConsumedQuota;
            }

            if (billingBreakdown != null) {
                log.debug("[{}] Tiered billing breakdown total_cost={}", requestId, billingBreakdown.getTotalCost());
                if (billingBreakdown.getItems() != null) {
                    for (BillingDetailItem item : billingBreakdown.getItems()) {
                        log.debug("[{}] BillingDetailItem|feeType={}|sourceId={}|usage={}|unitPrice={}|coefficient={}|amount={}",
                                requestId,
                                Objects.toString(item.getFeeType(), "-"),
                                Objects.toString(item.getSourceId(), "-"),
                                Objects.toString(item.getUsage(), "-"),
                                Objects.toString(item.getUnitPrice(), "-"),
                                Objects.toString(item.getCoefficient(), "-"),
                                Objects.toString(item.getAmount(), "-"));
                    }
                }
            }

            billingService.settle(userId, tokenId, actualQuota, preConsumedQuota, null);
            // 生成 other 信息
            Map<String, Object> otherMap = JsonUtil.toMap(JsonUtil.toJson(actualContext));
            if (billingBreakdown != null) {
                otherMap.put("billing_details", billingBreakdown);
            }
            String otherInfo = JsonUtil.toJson(otherMap);
            logRecord.setOther(otherInfo);
            logRecord.setChannelId(channel.getId());
            logRecord.setQuota(actualQuota);
            logRecord.setCallStatus("SUCCESS");
            logService.recordConsumeLog(logRecord);

            log.info("[{}] Request completed in {}ms, Quota: {}", requestId, useTime, actualQuota);

            // 记录成功状态
            if (selectedRuntimeState != null) {
                selectedRuntimeState.onSuccess();
            }

        } catch (Exception e) {
            log.error("[{}] Relay error: {}", requestId, e.getMessage(), e);

            // 记录失败状态（401/403配置错误不计入熔断）
            if (selectedRuntimeState != null) {
                boolean isConfigError = e.getMessage() != null &&
                        (e.getMessage().contains("401") || e.getMessage().contains("403") ||
                                e.getMessage().contains("Unauthorized") || e.getMessage().contains("Forbidden"));
                selectedRuntimeState.onFailure(isConfigError);
            }

            if (!response.isCommitted()) {
                sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
            }
            logRecord.setContent("Error: " + e.getMessage());
            logRecord.setQuota(BigDecimal.ZERO);

            if (logRecord.getPromptTokens() == null) {
                logRecord.setPromptTokens(0);
            }
            if (logRecord.getCompletionTokens() == null) {
                logRecord.setCompletionTokens(0);
            }

            try {
                Long userId = (Long) request.getAttribute("user_id");
                Long tokenId = (Long) request.getAttribute("token_id");
                Boolean unlimitedQuota = (Boolean) request.getAttribute("token_unlimited_quota");

                if (preConsumedQuota.compareTo(BigDecimal.ZERO) > 0) {
                    billingService.refund(userId, tokenId, preConsumedQuota, null);
                }
                logRecord.setCallStatus("FAILED");
                logService.recordLog(logRecord);
            } catch (Exception ex) {
                log.error("Failed to save log or refund: {}", ex.getMessage());
            }
        }
    }

    /**
     * 判断当前转发模式是否为任务型媒体端点（图片/视频/音频）。
     */
    private boolean isTaskMediaMode(RelayMode relayMode) {
        return relayMode == RelayMode.IMAGES_GENERATIONS
                || relayMode == RelayMode.IMAGES_EDITS
                || relayMode == RelayMode.VIDEO_GENERATIONS
                || relayMode == RelayMode.VIDEOS_GENERATIONS_PLURAL
                || relayMode == RelayMode.VIDEOS
                || relayMode == RelayMode.AUDIO_SPEECH
                || relayMode == RelayMode.JIMENG
                || relayMode == RelayMode.KLING;
    }

    /**
     * 找到能处理该模型的任务插件：插件 models 列表包含该模型（或映射的对外名），且插件绑定渠道命中当前渠道。
     */
    private com.newapi.yzjs.entity.TaskPlugin findPluginForModel(String modelName, Channel channel) {
        if (modelName == null) return null;
        java.util.List<com.newapi.yzjs.entity.TaskPlugin> plugins = taskPluginService.listEnabled();
        if (plugins == null) return null;
        for (com.newapi.yzjs.entity.TaskPlugin plugin : plugins) {
            if (plugin.getAdapterType() == null) continue;
            // 绑定渠道必须匹配（插件走自己的渠道密钥）
            if (plugin.getChannelId() != null && !plugin.getChannelId().equals(channel.getId())) continue;
            boolean hasAdapter = taskPluginAdapters.stream().anyMatch(a ->
                    plugin.getAdapterType().equalsIgnoreCase(a.adapterType()));
            if (!hasAdapter) continue;
            if (pluginSupportsModel(plugin, modelName)) return plugin;
        }
        return null;
    }

    private boolean pluginSupportsModel(com.newapi.yzjs.entity.TaskPlugin plugin, String modelName) {
        String models = plugin.getModels();
        if (models == null || models.isBlank()) return false;
        for (String line : models.split("[,\\r\\n]+")) {
            String m = line.trim();
            if (m.isEmpty()) continue;
            // 支持 "public=upstream" 映射，也支持裸模型名
            if (m.contains("=")) {
                String pub = m.substring(0, m.indexOf('=')).trim();
                String up = m.substring(m.indexOf('=') + 1).trim();
                if (pub.equals(modelName) || up.equals(modelName)) return true;
            } else if (m.equals(modelName)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 把标准媒体请求转成任务插件任务，返回 task_id（异步语义）。
     */
    private void handleTaskPluginRelay(HttpServletRequest request, HttpServletResponse response,
                                       com.newapi.yzjs.entity.TaskPlugin plugin, String modelName,
                                       String requestBody, Long userId, Long tokenId, Log logRecord) {
        com.newapi.yzjs.task.adapter.TaskPluginAdapter adapter = taskPluginAdapters.stream()
                .filter(a -> plugin.getAdapterType().equalsIgnoreCase(a.adapterType()))
                .findFirst().orElse(null);
        if (adapter == null) {
            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "任务插件适配器不可用");
            return;
        }
        Map<String, Object> body = new LinkedHashMap<>();
        try {
            cn.hutool.json.JSONObject req = JSONUtil.parseObj(requestBody);
            for (String key : req.keySet()) body.put(key, req.get(key));
        } catch (Exception ignore) { }
        // 解析对外名到上游名
        String upstreamModel = modelName;
        String models = plugin.getModels();
        if (models != null) {
            for (String line : models.split("[,\\r\\n]+")) {
                String m = line.trim();
                int sep = m.indexOf('=');
                if (sep > 0 && m.substring(0, sep).trim().equals(modelName)) {
                    upstreamModel = m.substring(sep + 1).trim();
                    break;
                }
            }
        }
        body.put("model", upstreamModel);
        try {
            com.newapi.yzjs.task.adapter.TaskCreateResult created = adapter.create(plugin, body);
            logRecord.setQuota(BigDecimal.ZERO);
            logRecord.setContent("task_id=" + created.getTaskId());
            logRecord.setCallStatus("SUCCESS");
            logService.recordLog(logRecord);
            Map<String, Object> result = new LinkedHashMap<>();
            result.put("task_id", created.getTaskId());
            result.put("task_ids", created.safeTaskIds());
            result.put("model", modelName);
            result.put("async", true);
            result.put("status_endpoint", "/v1/tasks/" + plugin.getPluginKey() + "/{taskId}");
            writeJsonResponse(response, HttpStatus.OK, result);
        } catch (Exception e) {
            log.error("[TaskPluginRelay] 创建任务失败 model={}: {}", modelName, e.getMessage());
            sendError(response, HttpStatus.INTERNAL_SERVER_ERROR, "创建任务失败: " + e.getMessage());
        }
    }

    private void writeJsonResponse(HttpServletResponse response, HttpStatus status, Object body) {
        try {
            response.setStatus(status.value());
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(JSONUtil.toJsonStr(body));
            response.getWriter().flush();
        } catch (IOException e) {
            log.error("写入响应失败", e);
        }
    }

    // ==================== Helper Methods ====================

    private Usage buildEstimatedUsage() {
        Usage usage = new Usage();
        usage.setPromptTokens(100);
        usage.setCompletionTokens(50);
        usage.setTotalTokens(150);
        return usage;
    }

    private String extractModelNameFromPath(HttpServletRequest request, RelayMode relayMode) {
        String uri = request.getRequestURI();
        if (uri.contains("/v1beta/models/")) {
            int start = uri.indexOf("/v1beta/models/") + "/v1beta/models/".length();
            int end = uri.indexOf(":");
            if (end > start) {
                return uri.substring(start, end);
            }
        }
        return null;
    }

    private ModelCategoryEnum resolveModelCategory(RelayMode relayMode) {
        if (relayMode == null) {
            return ModelCategoryEnum.TEXT;
        }
        switch (relayMode) {
            case CHAT_COMPLETIONS:
            case COMPLETIONS:
            case CLAUDE_MESSAGES:
            case RESPONSES:
            case GEMINI_RELAY:
            case MODERATIONS:
            case RERANK:
                return ModelCategoryEnum.TEXT;
            case EMBEDDINGS:
            case GEMINI_EMBED:
                return ModelCategoryEnum.EMBEDDING;
            case IMAGES_GENERATIONS:
            case IMAGES_EDITS:
            case GEMINI_PREDICT:
                return ModelCategoryEnum.VISION_IMAGE;
            case AUDIO_SPEECH:
            case AUDIO_TRANSCRIPTIONS:
            case AUDIO_TRANSLATIONS:
                return ModelCategoryEnum.VOICE;
            case VIDEO_GENERATIONS:
            case VIDEOS_GENERATIONS_PLURAL:
            case VIDEOS:
            case JIMENG:
            case KLING:
            case MUX_CREATE:
            case MUX_STATUS:
            case MUX_RESULT:
                return ModelCategoryEnum.VISION_VIDEO;
            default:
                return ModelCategoryEnum.TEXT;
        }
    }

    private PricingContext buildPreEstimateContext(Usage estimatedUsage, ModelCategoryEnum modelCategory, GeneralOpenAIRequest request) {
        PricingContext.PricingContextBuilder builder = PricingContext.builder()
                .modelCategory(modelCategory)
                .isPreEstimate(true);

        if (estimatedUsage != null) {
            builder.inputTokens(estimatedUsage.getPromptTokens() != null ? estimatedUsage.getPromptTokens().longValue() : 100L);
            builder.outputTokens(estimatedUsage.getCompletionTokens() != null ? estimatedUsage.getCompletionTokens() : 50);
            builder.cacheReadTokens(extractCacheReadTokens(estimatedUsage));
        }

        if (request != null && request.getEffectiveMaxTokens() != null) {
            builder.maxOutputTokens(request.getEffectiveMaxTokens().longValue());
        }

        if (modelCategory == ModelCategoryEnum.VISION_IMAGE && request != null) {
            int[] dims = parseImageSizeDims(request.getSize());
            builder.outputImageCount(request.getN() != null ? request.getN().longValue() : 1L)
                    .imageWidth(dims[0])
                    .imageHeight(dims[1]);
        }

        builder.requestTime(new Date());
        return builder.build();
    }

    private PricingContext buildActualContext(Usage actualUsage, ModelCategoryEnum modelCategory) {
        PricingContext.PricingContextBuilder builder = PricingContext.builder()
                .modelCategory(modelCategory)
                .isPreEstimate(false);

        if (actualUsage != null) {
            builder.inputTokens(actualUsage.getPromptTokens() != null ? actualUsage.getPromptTokens().longValue() : 0L);
            builder.outputTokens(actualUsage.getCompletionTokens() != null ? actualUsage.getCompletionTokens() : 0);
            builder.cacheReadTokens(extractCacheReadTokens(actualUsage));
        }
        builder.requestTime(new Date());
        return builder.build();
    }

    /**
     * 从上游 Usage 中提取缓存读取 Token 数，优先级：prompt_cache_hit_tokens > input_tokens_details.cached_tokens > prompt_tokens_details.cached_tokens
     */
    private long extractCacheReadTokens(Usage usage) {
        if (usage == null) {
            return 0L;
        }
        if (usage.getPromptCacheHitTokens() != null) {
            return usage.getPromptCacheHitTokens().longValue();
        }
        if (usage.getInputTokensDetails() != null && usage.getInputTokensDetails().getCachedTokens() != null) {
            return usage.getInputTokensDetails().getCachedTokens().longValue();
        }
        if (usage.getPromptTokensDetails() != null && usage.getPromptTokensDetails().getCachedTokens() != null) {
            return usage.getPromptTokensDetails().getCachedTokens().longValue();
        }
        return 0L;
    }

    private void sendError(HttpServletResponse response, HttpStatus status, String message) {
        try {
            response.setStatus(status.value());
            response.setContentType("application/json; charset=UTF-8");
            Map<String, Object> errorResponse = new HashMap<>();
            Map<String, Object> error = new HashMap<>();
            error.put("message", message);
            error.put("type", "error");
            errorResponse.put("error", error);
            response.getWriter().write(JsonUtil.toJson(errorResponse));
        } catch (Exception e) {
            log.error("Failed to send error response: {}", e.getMessage());
        }
    }

    private void sendNotImplemented(HttpServletResponse response, String message) {
        try {
            response.setStatus(HttpStatus.NOT_IMPLEMENTED.value());
            response.setContentType("application/json; charset=UTF-8");
            Map<String, Object> errorResponse = new HashMap<>();
            Map<String, Object> error = new HashMap<>();
            error.put("message", message);
            error.put("type", "not_implemented");
            errorResponse.put("error", error);
            response.getWriter().write(JsonUtil.toJson(errorResponse));
        } catch (Exception e) {
            log.error("Failed to send 501 response: {}", e.getMessage());
        }
    }

    static boolean isModelAllowedByToken(Boolean limitsEnabled, String modelLimits, String modelName) {
        if (!Boolean.TRUE.equals(limitsEnabled)) {
            return true;
        }
        if (modelName == null || modelName.isBlank() || modelLimits == null || modelLimits.isBlank()) {
            return false;
        }
        return Arrays.stream(modelLimits.split(","))
                .map(String::trim)
                .anyMatch(limit -> limit.equals(modelName) || limit.equals("*"));
    }

    static boolean isTaskOwnedByUser(Log taskLog, Long currentUserId) {
        return taskLog != null
                && currentUserId != null
                && taskLog.getUserId() != null
                && currentUserId.equals(taskLog.getUserId().longValue());
    }

    boolean isRawPassthroughMode(RelayMode mode) {
        if (mode == null) {
            return false;
        }
        switch (mode) {
            case MUX_CREATE:
            case KLING:
            case JIMENG:
            case VIDEO_GENERATIONS:
            case VIDEOS_GENERATIONS_PLURAL:
            case VIDEOS:
                return true;
            default:
                return false;
        }
    }

    String extractStringField(String requestBody, String fieldName) {
        try {
            if (requestBody != null && !requestBody.isEmpty()) {
                cn.hutool.json.JSONObject json = JSONUtil.parseObj(requestBody);
                return json.getStr(fieldName);
            }
        } catch (Exception e) {
        }
        return null;
    }

    Boolean extractBooleanField(String requestBody, String fieldName) {
        try {
            if (requestBody != null && !requestBody.isEmpty()) {
                cn.hutool.json.JSONObject json = JSONUtil.parseObj(requestBody);
                if (json.containsKey(fieldName)) {
                    return json.getBool(fieldName);
                }
            }
        } catch (Exception e) {
        }
        return null;
    }

    /**
     * Parse MUX request body JSON to extract duration and resolution.
     * Uses cn.hutool.json.JSONUtil.parseObj(requestBody). getInt("duration"), getStr("resolution")
     * Returns a 2-element Object array: [0]=Long durationSeconds (null if missing), [1]=String resolution (null if missing)
     */
    Object[] parseMuxBillingParams(String requestBody) {
        Long duration = null;
        String resolution = null;
        try {
            if (requestBody != null && !requestBody.isEmpty()) {
                cn.hutool.json.JSONObject json = cn.hutool.json.JSONUtil.parseObj(requestBody);
                if (json.containsKey("duration")) {
                    Object d = json.get("duration");
                    if (d != null) duration = ((Number) d).longValue();
                }
                if (json.containsKey("resolution")) {
                    resolution = json.getStr("resolution");
                }
            }
        } catch (Exception e) {
            // ignore parse errors, fall through to nulls
        }
        return new Object[]{duration, resolution};
    }

    /**
     * Parse standard resolution strings (480p/720p/1080p/2k/4k/2160p) to width/height.
     * Returns int[]{width, height} or nulls if unknown.
     */
    private int[] parseResolutionDims(String resolution) {
        if (resolution == null || resolution.isBlank()) return new int[]{0, 0};
        String r = resolution.trim().toLowerCase();
        switch (r) {
            case "480p": return new int[]{854, 480};
            case "720p": return new int[]{1280, 720};
            case "1080p": return new int[]{1920, 1080};
            case "2k": return new int[]{2560, 1440};
            case "1440p": return new int[]{2560, 1440};
            case "4k":
            case "2160p": return new int[]{3840, 2160};
            default: return new int[]{0, 0};
        }
    }

    /**
     * Parse image size strings (WxH / WXH / W×H / W*H) to width/height dimensions.
     * Supports separators: x/X (case-insensitive), × (Unicode U+00D7), *
     * Returns int[]{width, height} or {0, 0} if invalid or any exception.
     */
    private int[] parseImageSizeDims(String size) {
        try {
            if (size == null || size.isBlank()) return new int[]{0, 0};
            String[] parts = size.split("[xX×\\*]");
            if (parts.length != 2) return new int[]{0, 0};
            int w = Integer.parseInt(parts[0].trim());
            int h = Integer.parseInt(parts[1].trim());
            if (w <= 0 || h <= 0) return new int[]{0, 0};
            return new int[]{w, h};
        } catch (Exception e) {
            return new int[]{0, 0};
        }
    }

    /**
     * Parse images request body JSON to extract n and size billing params.
     * Uses cn.hutool.json.JSONUtil.parseObj(requestBody). getLong("n"), getStr("size")
     * Returns a 2-element Object array: [0]=Long n (null if missing), [1]=String size (null if missing)
     */
    Object[] parseImagesBillingParams(String requestBody) {
        Long n = null;
        String size = null;
        try {
            if (requestBody != null && !requestBody.isEmpty()) {
                cn.hutool.json.JSONObject json = cn.hutool.json.JSONUtil.parseObj(requestBody);
                if (json.containsKey("n")) {
                    Object num = json.get("n");
                    if (num != null) n = ((Number) num).longValue();
                }
                if (json.containsKey("size")) {
                    size = json.getStr("size");
                }
            }
        } catch (Exception e) {
            // ignore parse errors, fall through to nulls
        }
        return new Object[]{n, size};
    }

    /**
     * 解析音频请求的计费参数。
     * <p>
     * TTS（AUDIO_SPEECH）：输入为 JSON 请求体，按 input 文本估算输入 Token 数，
     * 并按文本长度与 speed 估算输出音频时长（秒）。
     * 转录/翻译（AUDIO_TRANSCRIPTIONS / AUDIO_TRANSLATIONS）：输入为 multipart 音频文件，
     * 输入不按 Token 计费（inputTokens=0），音频时长由文件大小估算
     * （按 16kHz/16bit/单声道 PCM 约 32000 字节/秒，与 OpenAI whisper 惯例一致，时长估算偏向保守）。
     * </p>
     * 返回 2 元素 Object 数组：[0]=Long inputTokens，[1]=Long outputSeconds（预估算与实算复用同一估算值，
     * 因语音类上游响应通常不返回 usage，无法获得真实用量）。
     */
    Object[] parseAudioBillingParams(String requestBody, MultipartFormData formData, RelayMode relayMode) {
        if (relayMode == RelayMode.AUDIO_SPEECH) {
            String input = extractStringField(requestBody, "input");
            if (input == null || input.isBlank()) {
                return new Object[]{0L, 60L};
            }
            Double speed = 1.0;
            try {
                if (requestBody != null && !requestBody.isEmpty()) {
                    cn.hutool.json.JSONObject json = JSONUtil.parseObj(requestBody);
                    if (json.containsKey("speed")) {
                        speed = json.getDouble("speed", 1.0);
                    }
                }
            } catch (Exception e) {
                // ignore parse errors, fall back to default speed
            }
            if (speed == null || speed <= 0) {
                speed = 1.0;
            }
            return new Object[]{estimateVoiceInputTokens(input), estimateSpeechSeconds(input, speed)};
        }
        // 转录/翻译：multipart 音频文件按字节估算时长
        if (formData != null && !formData.getFiles().isEmpty()) {
            byte[] content = formData.getFiles().get(0).getContent();
            long fileBytes = content != null ? content.length : 0L;
            if (fileBytes > 0) {
                long seconds = Math.max(1L, fileBytes / 32000L);
                return new Object[]{0L, Math.min(seconds, 14400L)};
            }
        }
        return new Object[]{0L, 60L};
    }

    /**
     * 估算文本对应的 Token 数：CJK 字符 1 字≈1 Token，其余约 4 字符≈1 Token。
     */
    private long estimateVoiceInputTokens(String text) {
        if (text == null || text.isEmpty()) {
            return 0L;
        }
        int cjk = 0;
        int other = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN) {
                cjk++;
            } else {
                other++;
            }
        }
        long tokens = cjk + (other + 3) / 4;
        return Math.max(1L, tokens);
    }

    /**
     * 按文本长度与语速估算 TTS 输出音频时长（秒）。
     * 默认语速约 12 字符/秒，下限 1 秒，上限 4 小时（14400 秒）。
     */
    private long estimateSpeechSeconds(String text, double speed) {
        if (text == null || text.isEmpty()) {
            return 60L;
        }
        long seconds = Math.max(1L, (long) Math.ceil(text.length() / (12.0 * speed)));
        return Math.min(seconds, 14400L);
    }

    private boolean isMultipartRequest(HttpServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null && contentType.toLowerCase().startsWith("multipart/form-data");
    }

    private MultipartFormData readMultipartFormData(HttpServletRequest request) throws Exception {
        MultipartFormData formData = new MultipartFormData();
        for (Part part : request.getParts()) {
            String name = part.getName();
            if (part.getSubmittedFileName() != null) {
                byte[] content = part.getInputStream().readAllBytes();
                formData.addFile(new MultipartFormData.FilePart(name, part.getSubmittedFileName(), part.getContentType(), content));
            } else {
                formData.addField(name, readPartValue(part));
            }
        }
        return formData;
    }

    private String readPartValue(Part part) throws IOException {
        try (java.io.InputStream is = part.getInputStream()) {
            return new String(is.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }

    private String buildMultipartBillingJson(MultipartFormData formData) {
        cn.hutool.json.JSONObject json = new cn.hutool.json.JSONObject();
        String model = formData.getField("model");
        if (model != null && !model.isEmpty()) {
            json.set("model", model);
        }
        String prompt = formData.getField("prompt");
        if (prompt != null) {
            json.set("prompt", prompt);
        }
        String nStr = formData.getField("n");
        if (nStr != null && !nStr.trim().isEmpty()) {
            try {
                json.set("n", Long.parseLong(nStr.trim()));
            } catch (Exception ignored) {
                // ignore invalid n, fall through to defaults
            }
        }
        String size = formData.getField("size");
        if (size != null && !size.isEmpty()) {
            json.set("size", size);
        }
        return json.toString();
    }

    /**
     * Check whether the given RelayMode represents a vision/image generation mode.
     * Returns true for IMAGES_GENERATIONS / IMAGES_EDITS / GEMINI_PREDICT, false otherwise.
     */
    private boolean isVisionImageMode(RelayMode mode) {
        if (mode == null) return false;
        switch (mode) {
            case IMAGES_GENERATIONS:
            case IMAGES_EDITS:
            case GEMINI_PREDICT:
                return true;
            default:
                return false;
        }
    }
}
