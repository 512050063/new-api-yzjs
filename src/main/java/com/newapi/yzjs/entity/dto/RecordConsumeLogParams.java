package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "RecordConsumeLogParams", description = "记录消费日志参数")
public class RecordConsumeLogParams implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "渠道ID")
    private Long channelId;

    @Schema(description = "提示词token数")
    private Integer promptTokens;

    @Schema(description = "完成词token数")
    private Integer completionTokens;

    @Schema(description = "缓存读取token数")
    private Long cacheReadTokens;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "令牌名称")
    private String tokenName;

    @Schema(description = "配额")
    private BigDecimal quota;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "令牌ID")
    private Long tokenId;

    @Schema(description = "使用时间(秒)")
    private Integer useTimeSeconds;

    @Schema(description = "是否流式")
    private Boolean isStream;

    @Schema(description = "组")
    private String group;

    @Schema(description = "其他信息")
    private Map<String, Object> other;
}
