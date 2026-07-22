package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("checkins")
@Schema(description = "签到")
public class Checkin implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "签到记录ID")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Integer userId;

    @TableField("checkin_date")
    @Schema(description = "签到日期")
    private String checkinDate;

    @TableField("quota_awarded")
    @Schema(description = "奖励配额")
    private Integer quotaAwarded;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Date createdAt;
}
