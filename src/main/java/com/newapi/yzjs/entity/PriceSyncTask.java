package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("price_sync_task")
@Schema(description = "价格同步任务")
public class PriceSyncTask extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("operator_id")
    private Long operatorId;

    @TableField("status")
    private String status;

    @TableField("source_count")
    private Integer sourceCount;

    @TableField("model_count")
    private Integer modelCount;

    @TableField("details_json")
    private String detailsJson;

    @TableField("finished_at")
    private Long finishedAt;
}
