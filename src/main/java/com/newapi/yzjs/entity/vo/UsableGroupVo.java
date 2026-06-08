
package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@Schema(name = "UsableGroupVo", description = "可用分组视图对象")
public class UsableGroupVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "分组描述")
    private String desc;

    @Schema(description = "分组比例")
    private Double ratio;
}
