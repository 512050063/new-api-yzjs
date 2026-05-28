package com.newapi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.newapi.entity.Log;
import com.newapi.entity.dto.LogDto;
import com.newapi.entity.qo.LogQo;
import com.newapi.entity.vo.LogVo;

import java.util.List;
import java.util.Map;

public interface ILogService extends IService<Log> {




    List<LogVo> getLogsByTokenId(Integer tokenId);

    Map<String, Object> getLogsStat(LogQo qo);

    Map<String, Object> getUserLogsStat(Long userId, LogQo qo);

    boolean recordLog(Long userId, Integer type, String content);

    boolean recordLog(Log log);

    int deleteOldLogs(Long targetTimestamp, int limit);

    String exportLogs(LogQo qo, Integer pageNum, Integer pageSize);

    String exportUserLogs(Long userId, LogQo qo, Integer pageNum, Integer pageSize);
}
