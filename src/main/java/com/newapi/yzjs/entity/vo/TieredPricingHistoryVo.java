
package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "TieredPricingHistoryVo", description = "历史版本视图对象")
public class TieredPricingHistoryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "历史记录ID")
    private Long id;

    @Schema(description = "定价ID")
    private Long pricingId;

    @Schema(description = "版本号")
    private String version;

    @Schema(description = "快照数据")
    private String snapshotData;

    @Schema(description = "变更摘要")
    private String changeSummary;

    @Schema(description = "操作人ID")
    private Long operatorId;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
