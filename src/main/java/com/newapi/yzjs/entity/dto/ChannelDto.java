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
@Schema(name = "ChannelDto", description = "渠道数据传输对象")
public class ChannelDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "渠道ID")
    private Long id;

    @Schema(description = "渠道类型")
    private Integer type;

    @Schema(description = "渠道密钥")
    private String key;

    @Schema(description = "OpenAI组织ID")
    private String openAiOrganization;

    @Schema(description = "测试模型")
    private String testModel;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "渠道名称")
    private String name;

    @Schema(description = "权重")
    private Integer weight;

    @Schema(description = "基础URL")
    private String baseUrl;

    @Schema(description = "支持的模型")
    private String models;

    @Schema(description = "渠道组")
    private String group;

    @Schema(description = "模型映射")
    private String modelMapping;

    @Schema(description = "优先级")
    private Long priority;

    @Schema(description = "自动封禁")
    private Integer autoBan;

    @Schema(description = "标签")
    private String tag;

    @Schema(description = "设置")
    private String setting;

    @Schema(description = "参数覆盖")
    private String paramOverride;

    @Schema(description = "请求头覆盖")
    private String headerOverride;

    @Schema(description = "备注")
    private String remark;

}
