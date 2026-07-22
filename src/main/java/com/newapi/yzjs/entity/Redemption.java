package com.newapi.yzjs.entity;

import cn.hutool.db.DaoTemplate;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("redemptions")
@Schema(description = "兑换码")
public class Redemption extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField("`key`")
    @Schema(description = "兑换码")
    private String key;

    @TableField("`status`")
    @Schema(description = "状态")
    private Integer status;

    @TableField("`name`")
    @Schema(description = "名称")
    private String name;

    @TableField("quota")
    @Schema(description = "配额")
    private Long quota;

    @TableField("created_time")
    @Schema(description = "创建时间")
    private Date createdTime;

    @TableField("redeemed_time")
    @Schema(description = "兑换时间")
    private Date redeemedTime;

    @TableField("used_user_id")
    @Schema(description = "使用用户ID")
    private Long usedUserId;

    @TableField("expired_time")
    @Schema(description = "过期时间")
    private Date expiredTime;
}
