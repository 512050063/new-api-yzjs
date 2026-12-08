package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.newapi.yzjs.handler.BigintToDateTypeHandler;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@Schema(description = "基础实体类")
public class BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键ID")
    private Long id;

    @TableField(value = "created_at", fill = FieldFill.INSERT, typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "创建时间")
    private Date createdAt;

    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE, typeHandler = BigintToDateTypeHandler.class)
    @Schema(description = "更新时间")
    private Date updatedAt;

    @Schema(description = "删除标记")
    private Integer deleted;
}
