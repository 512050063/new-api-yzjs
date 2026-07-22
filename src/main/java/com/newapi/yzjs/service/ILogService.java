package com.newapi.yzjs.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.yzjs.entity.Log;
import com.newapi.yzjs.entity.dto.LogDto;
import com.newapi.yzjs.entity.dto.RecordConsumeLogParams;
import com.newapi.yzjs.entity.qo.LogQo;
import com.newapi.yzjs.entity.vo.LogVo;
import com.sun.jna.platform.win32.OaIdl;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface ILogService extends IService<Log> {

    List<LogVo> getLogsByTokenId(Integer tokenId);

    Map<String, Object> getLogsStat(LogQo qo);

    Map<String, Object> getUserLogsStat(Long userId, LogQo qo);

    boolean recordLog(Long userId, Integer type, String content);

    boolean recordLog(Long userId, Integer type, String content, Map<String, Object> adminInfo);

    boolean recordLog(Log log);

    boolean recordConsumeLog(Log log);

    boolean recordConsumeLog(HttpServletRequest request, Long userId, RecordConsumeLogParams params);

    boolean recordErrorLog(HttpServletRequest request, Long userId, Long channelId, String modelName,
                          String tokenName, String content, Long tokenId, Integer useTimeSeconds,
                          Boolean isStream, String group, Map<String, Object> other);

    boolean recordTopupLog(Long userId, String content, String callerIp, String paymentMethod,
                          String callbackPaymentMethod);

    int deleteOldLogs(Date targetTimestamp, int limit);

    String exportLogs(LogQo qo, Integer pageNum, Integer pageSize);

    String exportUserLogs(Long userId, LogQo qo, Integer pageNum, Integer pageSize);

    List<Log> selectPendingVideoTasks();

    List<Log> selectPendingMuxTasks();
}
