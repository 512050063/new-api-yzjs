package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("migration_history")
@Schema(description = "迁移历史")
public class MigrationHistory extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableField("migration_type")
    @Schema(description = "迁移类型")
    private String migrationType;

    @TableField("model_name")
    @Schema(description = "模型名称")
    private String modelName;

    @TableField("source_table")
    @Schema(description = "源表")
    private String sourceTable;

    @TableField("target_table")
    @Schema(description = "目标表")
    private String targetTable;

    @TableField("status")
    @Schema(description = "状态：0-失败，1-成功，2-跳过")
    private Integer status;

    @TableField("error_message")
    @Schema(description = "错误信息")
    private String errorMessage;

    @TableField("data_hash")
    @Schema(description = "数据哈希，用于比较数据是否变更")
    private String dataHash;

    @TableField("migrated_by")
    @Schema(description = "迁移操作者")
    private String migratedBy;
}
