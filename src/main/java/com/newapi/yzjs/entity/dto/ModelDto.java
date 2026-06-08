package com.newapi.yzjs.entity.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "ModelDto", description = "模型数据传输对象")
public class ModelDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "模型ID")
    private Long id;

    @Schema(description = "模型名称")
    private String modelName;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "供应商ID")
    private Integer vendorId;

    @Schema(description = "端点")
    private String endpoints;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "同步官方")
    private Integer syncOfficial;

    @Schema(description = "命名规则")
    private Integer nameRule;
}
