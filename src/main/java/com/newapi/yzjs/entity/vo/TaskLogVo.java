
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
@Schema(name = "TaskLogVo", description = "任务日志视图对象")
public class TaskLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "任务日志ID")
    private Long id;

    @Schema(description = "任务ID")
    private String taskId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "渠道ID")
    private Integer channelId;

    @Schema(description = "任务类型")
    private String type;

    @Schema(description = "任务状态")
    private String status;

    @Schema(description = "配额消耗")
    private Integer quota;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "进度")
    private Integer progress;

    @Schema(description = "开始时间戳")
    private Date startTimestamp;

    @Schema(description = "结束时间戳")
    private Date endTimestamp;

    @Schema(description = "创建时间")
    private Date createdAt;
}

