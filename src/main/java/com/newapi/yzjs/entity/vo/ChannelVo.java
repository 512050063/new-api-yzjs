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
@Schema(name = "ChannelVo", description = "渠道视图对象")
public class ChannelVo implements Serializable {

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

    @Schema(description = "创建时间")
    private Long createdTime;

    @Schema(description = "测试时间")
    private Long testTime;

    @Schema(description = "响应时间")
    private Integer responseTime;

    @Schema(description = "基础URL")
    private String baseUrl;

    @Schema(description = "其他配置")
    private String other;

    @Schema(description = "余额")
    private Double balance;

    @Schema(description = "余额更新时间")
    private Long balanceUpdatedTime;

    @Schema(description = "支持的模型")
    private String models;

    @Schema(description = "渠道组")
    private String group;

    @Schema(description = "已使用配额")
    private Long usedQuota;

    @Schema(description = "模型映射")
    private String modelMapping;

    @Schema(description = "状态码映射")
    private String statusCodeMapping;

    @Schema(description = "优先级")
    private Long priority;

    @Schema(description = "自动封禁")
    private Integer autoBan;

    @Schema(description = "其他信息")
    private String otherInfo;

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

    @Schema(description = "渠道信息")
    private String channelInfo;

    @Schema(description = "设置配置")
    private String settings;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

}
