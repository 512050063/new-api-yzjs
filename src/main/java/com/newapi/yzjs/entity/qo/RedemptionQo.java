package com.newapi.yzjs.entity.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "RedemptionQo", description = "兑换码查询对象")
public class RedemptionQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "兑换码ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "兑换码密钥")
    private String key;

    @Schema(description = "兑换码名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "使用用户ID")
    private Long usedUserId;

}
