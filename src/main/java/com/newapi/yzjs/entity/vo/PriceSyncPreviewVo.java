package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@Schema(name = "PriceSyncPreviewVo", description = "价格同步预览VO")
public class PriceSyncPreviewVo implements Serializable {

    private Long taskId;
    private Integer sourceCount;
    private Integer successCount;
    private Integer modelCount;
    private List<String> errors;
    private Map<String, List<PriceItem>> models;

    @Data
    @SuperBuilder
    @Schema(name = "PriceSyncPreviewVo.PriceItem", description = "单个来源的价格项")
    public static class PriceItem implements Serializable {
        private String sourceName;
        private Double modelRatio;
        private Double completionRatio;
        private Double cacheRatio;
        private Double modelPrice;
        private Boolean sameAsLocal;
    }
}
