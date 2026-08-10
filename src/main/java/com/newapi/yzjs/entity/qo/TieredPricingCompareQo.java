
package com.newapi.yzjs.entity.qo;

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
@Schema(name = "TieredPricingCompareQo", description = "全局 vs 渠道阶梯定价对比查询参数")
public class TieredPricingCompareQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "筛选渠道ID数组：null/空=不筛=全渠道；支持多选")
    private List<Long> channelIds;

    @Schema(description = "模型品类(文本/语音/视觉/向量)：模糊匹配model_category")
    private String modelCategory;

    @Schema(description = "定价模式(单一/阶梯/按次)：模糊匹配pricing_mode")
    private String pricingMode;

    @Schema(description = "关键词：模糊匹配 model_id 或 model_name")
    private String keyword;

    @Schema(description = "对比状态筛选：null/ALL=全部；其余：IDENTICAL/PARTIAL_DIFF/CHANNEL_MISSING/CHANNEL_PRIVATE/GLOBAL_MISSING；支持数组多值")
    private List<String> statusList;

    @Schema(description = "是否只看渠道比全局贵的单价：true=过滤；false/null=不过滤")
    private Boolean priceMoreThanGlobal;

    @Schema(description = "是否只看渠道比全局便宜的单价：true=过滤；false/null=不过滤")
    private Boolean priceLessThanGlobal;

    @Schema(description = "页码：从1开始，默认1")
    private Integer pageNo = 1;

    @Schema(description = "每页条数：默认20，最大200")
    private Integer pageSize = 20;
}
