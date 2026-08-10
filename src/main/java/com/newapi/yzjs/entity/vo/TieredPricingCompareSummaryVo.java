
package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description = "对比汇总：顶部胶囊统计 + 分页行")
public class TieredPricingCompareSummaryVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "完全一致数")
    private Long identical;

    @Schema(description = "部分差异数")
    private Long partialDiff;

    @Schema(description = "渠道缺失数")
    private Long channelMissing;

    @Schema(description = "渠道私有数")
    private Long channelPrivate;

    @Schema(description = "全局缺失数(理论罕见：渠道有但全局无且渠道pricing_scope=1且model_id非空)")
    private Long globalMissing;

    @Schema(description = "总匹配行数(筛选条件下总行数，分页total)")
    private Long totalRows;

    @Schema(description = "全局阶梯基准条数")
    private Integer globalBenchmarkCount;

    @Schema(description = "参与对比的渠道数")
    private Integer involvedChannelCount;

    @Schema(description = "分页行")
    private List<TieredPricingCompareRowVo> rows;
}
