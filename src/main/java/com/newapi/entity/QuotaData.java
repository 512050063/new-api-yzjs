package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("quota_data")
public class QuotaData implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("user_id")
    private Integer userId;

    @TableField("username")
    private String username;

    @TableField("model_name")
    private String modelName;

    @TableField("created_at")
    private Long createdAt;

    @TableField("token_used")
    private Integer tokenUsed;

    @TableField("count")
    private Integer count;

    @TableField("quota")
    private Integer quota;
}
