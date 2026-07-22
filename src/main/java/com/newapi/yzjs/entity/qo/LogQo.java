package com.newapi.yzjs.entity.qo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "LogQo", description = "日志查询对象")
public class LogQo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "日志ID")
    private Long id;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "日志类型")
    private Integer type;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "令牌名称")
    private String tokenName;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "渠道ID")
    private Integer channelId;

    @Schema(description = "令牌ID")
    private Integer tokenId;

    @Schema(description = "组")
    private String group;

    @Schema(description = "请求ID")
    private String requestId;

    @Schema(description = "上游请求ID")
    private String upstreamRequestId;

    @Schema(description = "开始时间")
    private Date startTime;

    @Schema(description = "结束时间")
    private Date endTime;

    @Schema(description = "开始时间戳")
    private Date startTimestamp;

    @Schema(description = "结束时间戳")
    private Date endTimestamp;

    @Schema(description = "渠道")
    private String channel;

}
