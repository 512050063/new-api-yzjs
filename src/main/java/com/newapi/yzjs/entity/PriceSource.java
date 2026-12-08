package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("price_source")
@Schema(description = "价格来源")
public class PriceSource extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("name")
    @Schema(description = "来源名称")
    private String name;

    @TableField("type")
    @Schema(description = "类型：preset/channel/custom")
    private String type;

    @TableField("base_url")
    @Schema(description = "API基础地址")
    private String baseUrl;

    @TableField("endpoint_type")
    @Schema(description = "端点类型：pricing/ratio_config/openrouter/custom")
    private String endpointType;

    @TableField("enabled")
    @Schema(description = "是否启用")
    private Integer enabled;

    @TableField("channel_id")
    @Schema(description = "关联渠道ID")
    private Long channelId;

    @TableField("extra_config")
    @Schema(description = "扩展配置JSON")
    private String extraConfig;
}
