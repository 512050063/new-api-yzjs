package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.dto.PriceSyncApplyDto;
import com.newapi.yzjs.entity.vo.PriceSyncPreviewVo;

import java.util.List;

public interface IPriceSyncService {

    /** 从启用的来源拉取价格并与本地比对，生成预览任务 */
    PriceSyncPreviewVo preview(List<Long> sourceIds);

    /** 管理员确认后批量写入 pricing 表 */
    int apply(PriceSyncApplyDto dto);

    /** 丢弃预览任务 */
    void discard(Long taskId);
}
