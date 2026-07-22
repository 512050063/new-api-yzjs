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
@Schema(name = "UserVo", description = "用户视图对象")
public class UserVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long id;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "显示名称")
    private String displayName;

    @Schema(description = "角色")
    private Integer role;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "GitHub ID")
    private String githubId;

    @Schema(description = "Discord ID")
    private String discordId;

    @Schema(description = "OIDC ID")
    private String oidcId;

    @Schema(description = "微信ID")
    private String wechatId;

    @Schema(description = "Telegram ID")
    private String telegramId;

    @Schema(description = "配额")
    private BigDecimal quota;

    @Schema(description = "已使用配额")
    private BigDecimal usedQuota;

    @Schema(description = "请求次数")
    private Integer requestCount;

    @Schema(description = "用户组")
    private String group;

    @Schema(description = "邀请码")
    private String affCode;

    @Schema(description = "邀请次数")
    private Integer affCount;

    @Schema(description = "邀请配额")
    private Integer affQuota;

    @Schema(description = "邀请历史配额")
    private Integer affHistoryQuota;

    @Schema(description = "邀请人ID")
    private Long inviterId;

    @Schema(description = "Linux Do ID")
    private String linuxDoId;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "Stripe客户ID")
    private String stripeCustomer;

    @Schema(description = "最后登录时间")
    private Long lastLoginAt;

    @Schema(description = "是否启用双因素认证")
    private Boolean twoFaEnabled;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

    @Schema(description = "访问令牌")
    private String token;

    @Schema(description = "用户设置JSON")
    private String setting;

}
