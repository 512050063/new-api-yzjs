
package com.newapi.yzjs.controller;

import com.newapi.yzjs.common.Result;
import com.newapi.yzjs.entity.MigrationHistory;
import com.newapi.yzjs.service.IMigrationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/migration")
@Tag(name = "数据迁移", description = "数据迁移管理接口")
public class MigrationController {

    private final IMigrationService migrationService;

    @Operation(summary = "从 Option 表迁移配置到 Pricing 表")
    @PostMapping("/options-to-pricing")
    public Result<IMigrationService.MigrationResult> migrateFromOptions(
            @RequestParam(defaultValue = "true") boolean incremental) {
        IMigrationService.MigrationResult result = migrationService.migrateFromOptions(incremental);
        return Result.ok(result);
    }

    @Operation(summary = "迁移单个模型的配置")
    @PostMapping("/single-model/{modelName}")
    public Result<IMigrationService.MigrationResult> migrateSingleModel(
            @PathVariable String modelName,
            @RequestParam(defaultValue = "false") boolean force) {
        IMigrationService.MigrationResult result = migrationService.migrateSingleModel(modelName, force);
        return Result.ok(result);
    }

    @Operation(summary = "验证 Pricing 数据完整性")
    @GetMapping("/validate")
    public Result<Boolean> validatePricingData() {
        boolean valid = migrationService.validatePricingData();
        return Result.ok(valid);
    }

    @Operation(summary = "比较 Option 表和 Pricing 表的差异")
    @GetMapping("/compare")
    public Result<Map<String, IMigrationService.DataDiff>> compareOptionAndPricing() {
        Map<String, IMigrationService.DataDiff> diff = migrationService.compareOptionAndPricing();
        return Result.ok(diff);
    }

    @Operation(summary = "获取迁移历史记录")
    @GetMapping("/history")
    public Result<List<MigrationHistory>> getMigrationHistory(
            @RequestParam(required = false) String migrationType) {
        List<MigrationHistory> history = migrationService.getMigrationHistory(migrationType);
        return Result.ok(history);
    }

    @Operation(summary = "获取失败的迁移记录")
    @GetMapping("/failed")
    public Result<List<MigrationHistory>> getFailedMigrations(
            @RequestParam(required = false) String migrationType) {
        List<MigrationHistory> failed = migrationService.getFailedMigrations(migrationType);
        return Result.ok(failed);
    }

    @Operation(summary = "回滚迁移")
    @PostMapping("/rollback/{migrationId}")
    public Result<Boolean> rollbackMigration(@PathVariable Long migrationId) {
        boolean success = migrationService.rollbackMigration(migrationId);
        return Result.ok(success);
    }
}
