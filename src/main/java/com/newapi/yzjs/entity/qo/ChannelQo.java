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
@Schema(name = "ChannelQo", description = "渠道查询对象")
public class ChannelQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "渠道ID")
    private Long id;

    @Schema(description = "渠道类型")
    private Integer type;

    @Schema(description = "渠道名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "渠道组")
    private String group;

    @Schema(description = "标签")
    private String tag;

    @Schema(description = "优先级")
    private Long priority;

}
