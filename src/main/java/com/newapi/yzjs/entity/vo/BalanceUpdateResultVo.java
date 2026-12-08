package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@Data
@SuperBuilder
@Schema(name = "BalanceUpdateResultVo", description = "渠道余额更新结果")
public class BalanceUpdateResultVo implements Serializable {

    private Long channelId;
    private String channelName;
    private Boolean success;
    private Double balance;
    private Double usedQuota;
    private String error;
    private Boolean disabled;
}
