package com.newapi.yzjs.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.newapi.yzjs.constant.LogType;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.User;
import com.newapi.yzjs.entity.dto.LogDto;
import com.newapi.yzjs.entity.dto.RecordConsumeLogParams;
import com.newapi.yzjs.entity.qo.LogQo;
import com.newapi.yzjs.entity.vo.LogVo;
import com.newapi.yzjs.mapper.LogMapper;
import com.newapi.yzjs.service.ILogService;
import com.newapi.yzjs.service.IUserService;

import com.newapi.yzjs.util.CommonUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.ArrayList;

import static java.util.stream.Collectors.joining;

@Slf4j
@Service
public class LogServiceImpl extends ServiceImpl<LogMapper, Log> implements ILogService {

    private final LogMapper logMapper;
    private final IUserService userService;
    private final com.newapi.yzjs.service.IQuotaDataService quotaDataService;

    public LogServiceImpl(LogMapper logMapper, IUserService userService, com.newapi.yzjs.service.IQuotaDataService quotaDataService) {
        this.logMapper = logMapper;
        this.userService = userService;
        this.quotaDataService = quotaDataService;
    }




    @Override
    public List<LogVo> getLogsByTokenId(Integer tokenId) {
        List<Log> logs = logMapper.selectLogsByTokenId(tokenId);
        return logs.stream().map(this::convertToVo).collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getLogsStat(LogQo qo) {
        if (qo == null) {
            qo = new LogQo();
        }
        Long startTimestamp = resolveStartTimestamp(qo);
        Long endTimestamp = resolveEndTimestamp(qo);
        Integer channelId = resolveChannelId(qo);

        BigDecimal usedQuota = logMapper.sumUsedQuota(
                qo.getType(),
                startTimestamp,
                endTimestamp,
                qo.getModelName(),
                qo.getUsername(),
                qo.getTokenName(),
                channelId,
                qo.getGroup()
        );

        Integer rpm = logMapper.countRpm(
                qo.getType(),
                startTimestamp,
                endTimestamp,
                qo.getModelName(),
                qo.getUsername(),
                qo.getTokenName(),
                channelId,
                qo.getGroup()
        );

        Integer tpm = logMapper.sumTpm(
                qo.getType(),
                startTimestamp,
                endTimestamp,
                qo.getModelName(),
                qo.getUsername(),
                qo.getTokenName(),
                channelId,
                qo.getGroup()
        );

        Map<String, Object> result = new HashMap<>();
        result.put("quota", usedQuota != null ? usedQuota : 0);
        result.put("rpm", rpm != null ? rpm : 0);
        result.put("tpm", tpm != null ? tpm : 0);
        return result;
    }

    @Override
    public Map<String, Object> getUserLogsStat(Long userId, LogQo qo) {
        if (qo == null) {
            qo = new LogQo();
        }
        qo.setUsername(null);
        Map<String, Object> result = new HashMap<>();

        if (userId != null) {
            LambdaQueryWrapper<Log> wrapper = buildQueryWrapper(qo, userId);
            if (qo.getType() == null) {
                wrapper.eq(Log::getType, LogType.CONSUME);
            }

            List<Log> logs = this.list(wrapper);
            BigDecimal totalQuota = logs.stream()
                    .filter(l -> l.getQuota() != null && l.getQuota().compareTo(BigDecimal.ZERO) > 0)
                    .map(Log::getQuota)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            int totalPromptTokens = logs.stream().mapToInt(l -> l.getPromptTokens() != null ? l.getPromptTokens() : 0).sum();
            int totalCompletionTokens = logs.stream().mapToInt(l -> l.getCompletionTokens() != null ? l.getCompletionTokens() : 0).sum();

            result.put("quota", totalQuota);
            result.put("rpm", logs.size());
            result.put("tpm", totalPromptTokens + totalCompletionTokens);
        } else {
            result.put("quota", 0);
            result.put("rpm", 0);
            result.put("tpm", 0);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordLog(Long userId, Integer type, String content) {
        Log log = new Log();
        log.setUserId(userId != null ? userId.intValue() : null);
        log.setType(type);
        log.setContent(content);
        log.setCreatedAt(System.currentTimeMillis() / 1000);
        
        if (userId != null) {
            User user = userService.getById(userId);
            if (user != null) {
                log.setUsername(user.getUsername());
            }
        }
        
        return this.save(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordLog(Long userId, Integer type, String content, Map<String, Object> adminInfo) {
        Log log = new Log();
        log.setUserId(userId != null ? userId.intValue() : null);
        log.setType(type);
        log.setContent(content);
        log.setCreatedAt(System.currentTimeMillis() / 1000);
        
        if (userId != null) {
            User user = userService.getById(userId);
            if (user != null) {
                log.setUsername(user.getUsername());
            }
        }
        
        if (adminInfo != null && !adminInfo.isEmpty()) {
            Map<String, Object> other = new HashMap<>();
            other.put("admin_info", adminInfo);
            log.setOther(CommonUtil.mapToJson(other));
        }
        
        return this.save(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordConsumeLog(HttpServletRequest request, Long userId, RecordConsumeLogParams params) {
        Log logInfo = new Log();
        logInfo.setUserId(userId != null ? userId.intValue() : null);
        logInfo.setType(LogType.CONSUME);
        logInfo.setContent(params.getContent());
        logInfo.setCreatedAt(System.currentTimeMillis() / 1000);
        logInfo.setPromptTokens(params.getPromptTokens());
        logInfo.setCompletionTokens(params.getCompletionTokens());
        logInfo.setTokenName(params.getTokenName());
        logInfo.setModelName(params.getModelName());
        logInfo.setQuota(params.getQuota());
        logInfo.setChannelId(params.getChannelId());
        logInfo.setTokenId(params.getTokenId());
        logInfo.setUseTime(params.getUseTimeSeconds());
        logInfo.setIsStream(params.getIsStream());
        logInfo.setGroup(params.getGroup());
        
        String username = null;
        if (userId != null) {
            User user = userService.getById(userId);
            if (user != null) {
                logInfo.setUsername(user.getUsername());
                username = user.getUsername();
            }
        }
        
        if (request != null) {
            String clientIp = getClientIp(request);
            logInfo.setIp(clientIp);
        }
        
        if (params.getOther() != null) {
            logInfo.setOther(CommonUtil.mapToJson(params.getOther()));
        }
        
        boolean saved = this.save(logInfo);
        
        // 记录配额数据到 quota_data 表
        if (saved && userId != null) {
            Integer tokenUsed = (params.getPromptTokens() != null ? params.getPromptTokens() : 0) + 
                               (params.getCompletionTokens() != null ? params.getCompletionTokens() : 0);
            try {
                quotaDataService.logQuotaData(
                    userId.intValue(),
                    username,
                    params.getModelName(),
                    params.getQuota(),
                    logInfo.getCreatedAt(),
                    tokenUsed
                );
            } catch (Exception e) {
                // 记录日志但不影响主要功能
                log.error("Failed to log quota data", e);
            }
        }
        
        return saved;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordConsumeLog(Log consumeLog) {
        if (consumeLog == null) {
            return false;
        }
        if (consumeLog.getCreatedAt() == null) {
            consumeLog.setCreatedAt(System.currentTimeMillis() / 1000);
        }
        consumeLog.setType(LogType.CONSUME);

        String username = consumeLog.getUsername();
        if (consumeLog.getUserId() != null && !StringUtils.hasText(username)) {
            User user = userService.getById(consumeLog.getUserId().longValue());
            if (user != null) {
                username = user.getUsername();
                consumeLog.setUsername(username);
            }
        }

        boolean saved = this.save(consumeLog);
        if (saved && consumeLog.getUserId() != null && shouldLogQuotaData(consumeLog)) {
            Integer tokenUsed = (consumeLog.getPromptTokens() != null ? consumeLog.getPromptTokens() : 0)
                    + (consumeLog.getCompletionTokens() != null ? consumeLog.getCompletionTokens() : 0);
            try {
                quotaDataService.logQuotaData(
                        consumeLog.getUserId(),
                        username,
                        consumeLog.getModelName(),
                        consumeLog.getQuota(),
                        consumeLog.getCreatedAt(),
                        tokenUsed
                );
            } catch (Exception e) {
                log.error("Failed to log quota data", e);
            }
        }

        return saved;
    }

    private boolean shouldLogQuotaData(Log log) {
        int tokenUsed = (log.getPromptTokens() != null ? log.getPromptTokens() : 0)
                + (log.getCompletionTokens() != null ? log.getCompletionTokens() : 0);
        BigDecimal quota = log.getQuota() != null ? log.getQuota() : BigDecimal.ZERO;
        return quota.compareTo(BigDecimal.ZERO) >= 0 && tokenUsed >= 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordErrorLog(HttpServletRequest request, Long userId, Long channelId, String modelName,
                                  String tokenName, String content, Long tokenId, Integer useTimeSeconds,
                                  Boolean isStream, String group, Map<String, Object> other) {
        Log log = new Log();
        log.setUserId(userId != null ? userId.intValue() : null);
        log.setType(LogType.ERROR);
        log.setContent(content);
        log.setCreatedAt(System.currentTimeMillis() / 1000);
        log.setPromptTokens(0);
        log.setCompletionTokens(0);
        log.setTokenName(tokenName);
        log.setModelName(modelName);
        log.setQuota(BigDecimal.ZERO);
        log.setChannelId(channelId);
        log.setTokenId(tokenId);
        log.setUseTime(useTimeSeconds);
        log.setIsStream(isStream);
        log.setGroup(group);
        
        if (userId != null) {
            User user = userService.getById(userId);
            if (user != null) {
                log.setUsername(user.getUsername());
            }
        }
        
        if (request != null) {
            String clientIp = getClientIp(request);
            log.setIp(clientIp);
        }
        
        if (other != null) {
            log.setOther(CommonUtil.mapToJson(other));
        }
        
        return this.save(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordTopupLog(Long userId, String content, String callerIp, String paymentMethod,
                                  String callbackPaymentMethod) {
        Log log = new Log();
        log.setUserId(userId != null ? userId.intValue() : null);
        log.setType(LogType.TOPUP);
        log.setContent(content);
        log.setCreatedAt(System.currentTimeMillis() / 1000);
        log.setIp(callerIp);
        
        if (userId != null) {
            User user = userService.getById(userId);
            if (user != null) {
                log.setUsername(user.getUsername());
            }
        }
        
        Map<String, Object> adminInfo = new HashMap<>();
        adminInfo.put("caller_ip", callerIp);
        adminInfo.put("payment_method", paymentMethod);
        adminInfo.put("callback_payment_method", callbackPaymentMethod);
        
        Map<String, Object> other = new HashMap<>();
        other.put("admin_info", adminInfo);
        log.setOther(CommonUtil.mapToJson(other));
        
        return this.save(log);
    }

    private String getClientIp(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean recordLog(Log log) {
        if (log.getCreatedAt() == null) {
            log.setCreatedAt(System.currentTimeMillis() / 1000);
        }
        return this.save(log);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteOldLogs(Long targetTimestamp, int limit) {
        return logMapper.deleteOldLogs(targetTimestamp, limit);
    }

    private LogVo convertToVo(Log log) {
        LogVo vo = new LogVo();
        BeanUtils.copyProperties(log, vo);
        return vo;
    }

    @Override
    public String exportLogs(LogQo qo, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Log> wrapper = buildQueryWrapper(qo, null);
        Page<Log> page = this.page(Page.of(pageNum, pageSize), wrapper);
        return convertToCsv(page.getRecords());
    }

    @Override
    public String exportUserLogs(Long userId, LogQo qo, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<Log> wrapper = buildQueryWrapper(qo, userId);
        Page<Log> page = this.page(Page.of(pageNum, pageSize), wrapper);
        return convertToCsv(page.getRecords());
    }

    private LambdaQueryWrapper<Log> buildQueryWrapper(LogQo qo, Long userId) {
        LambdaQueryWrapper<Log> wrapper = new LambdaQueryWrapper<>();

        if (userId != null) {
            wrapper.eq(Log::getUserId, userId.intValue());
        }

        if (qo != null) {
            if (qo.getType() != null) {
                wrapper.eq(Log::getType, qo.getType());
            }
            if (StringUtils.hasText(qo.getTokenName())) {
                wrapper.like(Log::getTokenName, qo.getTokenName());
            }
            if (StringUtils.hasText(qo.getModelName())) {
                wrapper.like(Log::getModelName, qo.getModelName());
            }
            Long startTs = resolveStartTimestamp(qo);
            if (startTs != null) {
                wrapper.ge(Log::getCreatedAt, startTs);
            }
            Long endTs = resolveEndTimestamp(qo);
            if (endTs != null) {
                wrapper.le(Log::getCreatedAt, endTs);
            }
            if (StringUtils.hasText(qo.getUsername())) {
                wrapper.like(Log::getUsername, qo.getUsername());
            }
            Integer channelId = resolveChannelId(qo);
            if (channelId != null) {
                wrapper.eq(Log::getChannelId, channelId);
            }
            if (StringUtils.hasText(qo.getGroup())) {
                wrapper.eq(Log::getGroup, qo.getGroup());
            }
            if (StringUtils.hasText(qo.getRequestId())) {
                wrapper.eq(Log::getRequestId, qo.getRequestId());
            }
        }

        wrapper.orderByDesc(Log::getId);
        return wrapper;
    }

    private Long resolveStartTimestamp(LogQo qo) {
        if (qo == null) {
            return null;
        }
        return qo.getStartTimestamp() != null ? qo.getStartTimestamp() : qo.getStartTime();
    }

    private Long resolveEndTimestamp(LogQo qo) {
        if (qo == null) {
            return null;
        }
        return qo.getEndTimestamp() != null ? qo.getEndTimestamp() : qo.getEndTime();
    }

    private Integer resolveChannelId(LogQo qo) {
        if (qo == null) {
            return null;
        }
        if (qo.getChannelId() != null) {
            return qo.getChannelId();
        }
        if (!StringUtils.hasText(qo.getChannel())) {
            return null;
        }
        try {
            return Integer.parseInt(qo.getChannel());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String convertToCsv(List<Log> logs) {
        List<String> csvLines = new ArrayList<>();
        csvLines.add("ID,用户ID,创建时间,类型,内容,用户名,令牌名称,模型名称,配额,提示词Token,完成Token,用时,流式,渠道ID,令牌ID,组,IP,请求ID,其他");

        for (Log log : logs) {
            csvLines.add(String.join(",",
                escapeCsvValue(log.getId()),
                escapeCsvValue(log.getUserId()),
                escapeCsvValue(log.getCreatedAt()),
                escapeCsvValue(log.getType()),
                escapeCsvValue(log.getContent()),
                escapeCsvValue(log.getUsername()),
                escapeCsvValue(log.getTokenName()),
                escapeCsvValue(log.getModelName()),
                escapeCsvValue(log.getQuota()),
                escapeCsvValue(log.getPromptTokens()),
                escapeCsvValue(log.getCompletionTokens()),
                escapeCsvValue(log.getUseTime()),
                escapeCsvValue(log.getIsStream()),
                escapeCsvValue(log.getChannelId()),
                escapeCsvValue(log.getTokenId()),
                escapeCsvValue(log.getGroup()),
                escapeCsvValue(log.getIp()),
                escapeCsvValue(log.getRequestId()),
                escapeCsvValue(log.getOther())
            ));
        }

        return String.join("\n", csvLines);
    }

    private String escapeCsvValue(Object value) {
        if (value == null) {
            return "";
        }
        String strValue = value.toString();
        if (strValue.contains(",") || strValue.contains("\"") || strValue.contains("\n")) {
            strValue = "\"" + strValue.replace("\"", "\"\"") + "\"";
        }
        return strValue;
    }

    @Override
    public List<Log> selectPendingVideoTasks() {
        return logMapper.selectPendingVideoTasks();
    }

    @Override
    public List<Log> selectPendingMuxTasks() {
        return logMapper.selectPendingMuxTasks();
    }
}
