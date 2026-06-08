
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
@Schema(name = "Midjourney日志查询对象", description = "Midjourney日志查询对象")
public class MJLogQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "Midjourney任务ID")
    private String mjId;

    @Schema(description = "渠道ID")
    private Integer channelId;

    @Schema(description = "开始时间戳")
    private Long startTimestamp;

    @Schema(description = "结束时间戳")
    private Long endTimestamp;

}
