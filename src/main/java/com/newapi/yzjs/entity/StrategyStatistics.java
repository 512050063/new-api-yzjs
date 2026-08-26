package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Data
@TableName("strategy_statistics")
@Schema(description = "渠道策略统计表")
public class StrategyStatistics implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField("model_id")
    @Schema(description = "模型ID/模型名称")
    private String modelId;

    @TableField("strategy_enum")
    @Schema(description = "策略枚举: cost_first/latency_first/smart")
    private String strategyEnum;

    @TableField("priority_order")
    @Schema(description = "优先级序号, 从1开始越小越优先")
    private Integer priorityOrder;

    @TableField("channel_id")
    @Schema(description = "渠道ID")
    private Long channelId;

    @TableField("avg_latency")
    @Schema(description = "平均响应耗时(ms)")
    private BigDecimal avgLatency;

    @TableField("channel_cost")
    @Schema(description = "平均实际成本(元/次), 基于多点采样加权计算")
    private BigDecimal channelCost;

    @TableField("call_count")
    @Schema(description = "统计周期内调用次数")
    private Long callCount;

    @TableField("created_at")
    @Schema(description = "创建时间")
    private Date createdAt;

    @TableField("updated_at")
    @Schema(description = "更新时间")
    private Date updatedAt;
}
