package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TokenDto", description = "令牌数据传输对象")
public class TokenDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "令牌ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "令牌名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "过期时间")
    private Date expiredTime;

    @Schema(description = "剩余配额")
    private BigDecimal remainQuota;

    @Schema(description = "是否无限配额")
    private Boolean unlimitedQuota;

    @Schema(description = "是否启用模型限制")
    private Boolean modelLimitsEnabled;

    @Schema(description = "模型限制")
    private String modelLimits;

    @Schema(description = "允许的IP")
    private String allowIps;

    @Schema(description = "令牌组")
    private String group;

    @Schema(description = "是否跨组重试")
    private Boolean crossGroupRetry;

}
