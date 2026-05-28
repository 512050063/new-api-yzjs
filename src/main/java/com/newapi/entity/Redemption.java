package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("redemptions")
public class Redemption extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("user_id")
    private Long userId;

    @TableField("`key`")
    private String key;

    @TableField("`status`")
    private Integer status;

    @TableField("`name`")
    private String name;

    @TableField("quota")
    private Integer quota;

    @TableField("created_time")
    private Long createdTime;

    @TableField("redeemed_time")
    private Long redeemedTime;

    @TableField("used_user_id")
    private Long usedUserId;

    @TableField("expired_time")
    private Long expiredTime;
}
