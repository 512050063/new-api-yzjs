package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("checkins")
public class Checkin implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("user_id")
    private Integer userId;

    @TableField("checkin_date")
    private String checkinDate;

    @TableField("quota_awarded")
    private Integer quotaAwarded;

    @TableField("created_at")
    private Long createdAt;
}
