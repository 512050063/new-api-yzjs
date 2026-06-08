package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "SubscriptionPlanDto", description = "订阅计划数据传输对象")
public class SubscriptionPlanDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "计划ID")
    private Long id;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "副标题")
    private String subtitle;

    @Schema(description = "价格")
    private Double priceAmount;

    @Schema(description = "货币")
    private String currency;

    @Schema(description = "持续时间单位")
    private String durationUnit;

    @Schema(description = "持续时间值")
    private Integer durationValue;

    @Schema(description = "自定义秒数")
    private Long customSeconds;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "排序")
    private Integer sortOrder;

    @Schema(description = "Stripe价格ID")
    private String stripePriceId;

    @Schema(description = "Creem产品ID")
    private String creemProductId;

    @Schema(description = "每用户最大购买数")
    private Integer maxPurchasePerUser;

    @Schema(description = "升级组")
    private String upgradeGroup;

    @Schema(description = "总配额")
    private Long totalAmount;

    @Schema(description = "配额重置周期")
    private String quotaResetPeriod;

    @Schema(description = "配额重置自定义秒数")
    private Long quotaResetCustomSeconds;

}
