package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("tiered_pricing_history")
@Schema(description = "定价历史版本")
public class TieredPricingHistory extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("pricing_id")
    @Schema(description = "主表ID")
    private Long pricingId;

    @TableField("version")
    @Schema(description = "版本号")
    private String version;

    @TableField("snapshot_data")
    @Schema(description = "快照数据JSON")
    private String snapshotData;

    @TableField("change_summary")
    @Schema(description = "修改摘要")
    private String changeSummary;

    @TableField("operator_id")
    @Schema(description = "操作人ID")
    private Long operatorId;

}
