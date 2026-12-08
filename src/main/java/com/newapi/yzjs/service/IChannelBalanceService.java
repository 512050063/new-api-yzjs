package com.newapi.yzjs.service;

import com.newapi.yzjs.entity.vo.BalanceUpdateResultVo;

import java.util.List;

public interface IChannelBalanceService {

    /** 查询并更新单个渠道余额 */
    BalanceUpdateResultVo updateBalance(Long channelId);

    /** 批量更新所有启用渠道的余额（定时任务调用） */
    List<BalanceUpdateResultVo> updateAllEnabled();

    /** 自动禁用余额耗尽的渠道，返回禁用数量 */
    int autoDisableExhausted();
}
