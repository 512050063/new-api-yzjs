package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.newapi.util.JsonUtil;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("users")
public class User extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("username")
    private String username;

    @TableField("password")
    @JsonIgnore
    private String password;

    @TableField("display_name")
    private String displayName;

    @TableField("role")
    private Integer role;

    @TableField("status")
    private Integer status;

    @TableField("email")
    private String email;

    @TableField("github_id")
    private String githubId;

    @TableField("discord_id")
    private String discordId;

    @TableField("oidc_id")
    private String oidcId;

    @TableField("wechat_id")
    private String wechatId;

    @TableField("telegram_id")
    private String telegramId;

    @TableField("access_token")
    private String accessToken;

    @TableField("quota")
    private Integer quota;

    @TableField("used_quota")
    private Integer usedQuota;

    @TableField("request_count")
    private Integer requestCount;

    @TableField("`group`")
    private String group;

    @TableField("aff_code")
    private String affCode;

    @TableField("aff_count")
    private Integer affCount;

    @TableField("aff_quota")
    private Integer affQuota;

    @TableField("aff_history")
    private Integer affHistoryQuota;

    @TableField("inviter_id")
    private Long inviterId;

    @TableField("linux_do_id")
    private String linuxDoId;

    @TableField("setting")
    private String settingJson;

    @TableField("remark")
    private String remark;

    @TableField("stripe_customer")
    private String stripeCustomer;

    @TableField("last_login_at")
    private Long lastLoginAt;

    @TableField("two_fa_enabled")
    private Boolean twoFaEnabled;

    @TableField("two_fa_secret")
    private String twoFaSecret;

    @TableField("backup_codes")
    private String backupCodes;

    @TableField("passkeys")
    private String passkeys;


}
