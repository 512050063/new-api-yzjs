package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.newapi.yzjs.handler.BigintToDateTypeHandler;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
@Schema(description = "用户实体")
public class User extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("username")
    @Schema(description = "用户名")
    private String username;

    @TableField("password")
    @JsonIgnore
    @Schema(description = "密码")
    private String password;

    @TableField("display_name")
    @Schema(description = "显示名称")
    private String displayName;

    @TableField("role")
    @Schema(description = "角色")
    private Integer role;

    @TableField("status")
    @Schema(description = "状态")
    private Integer status;

    @TableField("email")
    @Schema(description = "邮箱")
    private String email;

    @TableField("github_id")
    @Schema(description = "GitHub ID")
    private String githubId;

    @TableField("discord_id")
    @Schema(description = "Discord ID")
    private String discordId;

    @TableField("oidc_id")
    @Schema(description = "OIDC ID")
    private String oidcId;

    @TableField("wechat_id")
    @Schema(description = "微信 ID")
    private String wechatId;

    @TableField("telegram_id")
    @Schema(description = "Telegram ID")
    private String telegramId;

    @TableField("access_token")
    @Schema(description = "访问令牌")
    private String accessToken;

    @TableField("quota")
    @Schema(description = "配额")
    private BigDecimal quota;

    @TableField("used_quota")
    @Schema(description = "已用配额")
    private BigDecimal usedQuota;

    @TableField("request_count")
    @Schema(description = "请求次数")
    private Integer requestCount;

    @TableField("`group`")
    @Schema(description = "用户组")
    private String group;

    @TableField("aff_code")
    @Schema(description = "邀请码")
    private String affCode;

    @TableField("aff_count")
    @Schema(description = "邀请人数")
    private Integer affCount;

    @TableField("aff_quota")
    @Schema(description = "邀请剩余配额")
    private Integer affQuota;

    @TableField("aff_history")
    @Schema(description = "邀请历史配额")
    private Integer affHistoryQuota;

    @TableField("inviter_id")
    @Schema(description = "邀请人ID")
    private Long inviterId;

    @TableField("linux_do_id")
    @Schema(description = "Linux Do ID")
    private String linuxDoId;

    @TableField("setting")
    @Schema(description = "用户设置JSON")
    private String settingJson;

    @TableField("remark")
    @Schema(description = "备注")
    private String remark;

    @TableField("stripe_customer")
    @Schema(description = "Stripe客户ID")
    private String stripeCustomer;

    @TableField(value = "last_login_at", typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "最后登录时间")
    private Date lastLoginAt;

    @TableField("two_fa_enabled")
    @Schema(description = "是否启用2FA")
    private Boolean twoFaEnabled;

    @TableField("two_fa_secret")
    @Schema(description = "2FA密钥")
    private String twoFaSecret;

    @TableField("backup_codes")
    @Schema(description = "备用验证码")
    private String backupCodes;

    @TableField("passkeys")
    @Schema(description = "Passkeys")
    private String passkeys;


}
