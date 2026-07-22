package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "RedemptionDto", description = "兑换码数据传输对象")
public class RedemptionDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "兑换码ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "兑换码名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "配额")
    private Long quota;

    @Schema(description = "过期时间")
    private Date expiredTime;

    private Integer count;

    @Schema(description = "仅更新状态")
    private Boolean statusOnly;

}
