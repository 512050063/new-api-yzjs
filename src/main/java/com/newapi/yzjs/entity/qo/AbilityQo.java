package com.newapi.yzjs.entity.qo;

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
@Schema(name = "AbilityQo", description = "能力查询对象")
public class AbilityQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "组")
    private String group;

    @Schema(description = "模型")
    private String model;

    @Schema(description = "渠道ID")
    private Long channelId;

    @Schema(description = "是否启用")
    private Boolean enabled;

    @Schema(description = "标签")
    private String tag;

}
