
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

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "UptimeMonitorVo", description = "系统运行状态监控视图对象")
public class UptimeMonitorVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "系统启动时间（毫秒时间戳）")
    private Long startTime;

    @Schema(description = "系统运行时长（毫秒）")
    private Long uptime;

    @Schema(description = "Java版本")
    private String javaVersion;

    @Schema(description = "Java虚拟机名称")
    private String vmName;

    @Schema(description = "Java虚拟机版本")
    private String vmVersion;

    @Schema(description = "操作系统名称")
    private String osName;

    @Schema(description = "操作系统版本")
    private String osVersion;

    @Schema(description = "操作系统架构")
    private String osArch;

    @Schema(description = "可用处理器数量")
    private Integer availableProcessors;

    @Schema(description = "总内存（MB）")
    private Long totalMemory;

    @Schema(description = "已用内存（MB）")
    private Long usedMemory;

    @Schema(description = "空闲内存（MB）")
    private Long freeMemory;

    @Schema(description = "最大内存（MB）")
    private Long maxMemory;

    @Schema(description = "内存使用率（百分比）")
    private Double memoryUsagePercent;
}

