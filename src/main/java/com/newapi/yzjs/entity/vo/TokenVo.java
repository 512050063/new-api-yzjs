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
import java.math.BigDecimal;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TokenVo", description = "令牌视图对象")
public class TokenVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "令牌ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "令牌密钥")
    private String key;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "令牌名称")
    private String name;

    @Schema(description = "创建时间")
    private Date createdTime;

    @Schema(description = "访问时间")
    private Date accessedTime;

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

    @Schema(description = "已使用配额")
    private BigDecimal usedQuota;

    @Schema(description = "令牌组")
    private String group;

    @Schema(description = "是否跨组重试")
    private Boolean crossGroupRetry;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
