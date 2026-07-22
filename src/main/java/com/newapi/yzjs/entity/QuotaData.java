package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("quota_data")
@Schema(description = "配额数据")
public class QuotaData implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "配额数据ID")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Integer userId;

    @TableField("username")
    @Schema(description = "用户名")
    private String username;

    @TableField("model_name")
    @Schema(description = "模型名称")
    private String modelName;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Date createdAt;

    @TableField("token_used")
    @Schema(description = "已使用Token")
    private Integer tokenUsed;

    @TableField("count")
    @Schema(description = "次数")
    private Integer count;

    @TableField("quota")
    @Schema(description = "配额")
    private BigDecimal quota;
}
