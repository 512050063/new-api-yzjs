package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "LogVo", description = "日志视图对象")
public class LogVo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日志ID")
    private Long id;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "日志类型")
    private Integer type;

    @Schema(description = "内容")
    private String content;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "令牌名称")
    private String tokenName;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "配额")
    private Integer quota;

    @Schema(description = "提示词token数")
    private Integer promptTokens;

    @Schema(description = "完成词token数")
    private Integer completionTokens;

    @Schema(description = "缓存读取token数")
    private Long cacheReadTokens;

    @Schema(description = "使用时间")
    private Integer useTime;

    @Schema(description = "是否流式")
    private Boolean isStream;

    @Schema(description = "渠道ID")
    private Integer channelId;

    @Schema(description = "渠道名称")
    private String channelName;

    @Schema(description = "令牌ID")
    private Integer tokenId;

    @Schema(description = "组")
    private String group;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "请求ID")
    private String requestId;

    @Schema(description = "上游请求ID")
    private String upstreamRequestId;

    @Schema(description = "其他信息")
    private String other;

}
