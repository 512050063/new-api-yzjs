package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "UserSubscriptionVo", description = "用户订阅视图对象")
public class UserSubscriptionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "订阅ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "计划ID")
    private Long planId;

    @Schema(description = "总配额")
    private Long amountTotal;

    @Schema(description = "已用配额")
    private Long amountUsed;

    @Schema(description = "开始时间")
    private Long startTime;

    @Schema(description = "结束时间")
    private Long endTime;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "最后重置时间")
    private Long lastResetTime;

    @Schema(description = "下次重置时间")
    private Long nextResetTime;

    @Schema(description = "升级组")
    private String upgradeGroup;

    @Schema(description = "之前的用户组")
    private String prevUserGroup;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
