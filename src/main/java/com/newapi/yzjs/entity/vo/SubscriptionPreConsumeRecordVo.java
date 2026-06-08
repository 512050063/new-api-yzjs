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

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "SubscriptionPreConsumeRecordVo", description = "订阅预消费记录视图对象")
public class SubscriptionPreConsumeRecordVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "记录ID")
    private Long id;

    @Schema(description = "请求ID")
    private String requestId;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "用户订阅ID")
    private Integer userSubscriptionId;

    @Schema(description = "预消费配额")
    private Long preConsumed;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private Long createdAt;

    @Schema(description = "更新时间")
    private Long updatedAt;

}
