
package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.vo.UptimeMonitorVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
@Tag(name = "系统监控", description = "系统监控接口")
public class SystemController {

    @Operation(summary = "获取系统运行状态")
    @GetMapping("/uptime/status")
    public Result<UptimeMonitorVo> getUptimeStatus() {
        RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
        Runtime runtime = Runtime.getRuntime();

        long startTime = runtimeMXBean.getStartTime();
        long uptime = runtimeMXBean.getUptime();

        long totalMemory = runtime.totalMemory() / (1024 * 1024);
        long freeMemory = runtime.freeMemory() / (1024 * 1024);
        long maxMemory = runtime.maxMemory() / (1024 * 1024);
        long usedMemory = totalMemory - freeMemory;
        double memoryUsagePercent = maxMemory > 0 ? (double) usedMemory / maxMemory * 100 : 0;

        UptimeMonitorVo vo = UptimeMonitorVo.builder()
                .startTime(startTime)
                .uptime(uptime)
                .javaVersion(System.getProperty("java.version"))
                .vmName(runtimeMXBean.getVmName())
                .vmVersion(runtimeMXBean.getVmVersion())
                .osName(System.getProperty("os.name"))
                .osVersion(System.getProperty("os.version"))
                .osArch(System.getProperty("os.arch"))
                .availableProcessors(runtime.availableProcessors())
                .totalMemory(totalMemory)
                .usedMemory(usedMemory)
                .freeMemory(freeMemory)
                .maxMemory(maxMemory)
                .memoryUsagePercent(memoryUsagePercent)
                .build();

        return Result.ok(vo);
    }
}

