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
@Schema(name = "RedemptionVo", description = "兑换码视图对象")
public class RedemptionVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "兑换码ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "兑换码密钥")
    private String key;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "兑换码名称")
    private String name;

    @Schema(description = "配额")
    private Integer quota;

    @Schema(description = "创建时间")
    private Long createdTime;

    @Schema(description = "兑换时间")
    private Long redeemedTime;

    @Schema(description = "使用用户ID")
    private Long usedUserId;

    @Schema(description = "过期时间")
    private Long expiredTime;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
