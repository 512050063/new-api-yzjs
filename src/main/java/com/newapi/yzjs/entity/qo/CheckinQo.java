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
@Schema(name = "CheckinQo", description = "签到查询对象")
public class CheckinQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "签到ID")
    private Long id;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "签到日期")
    private String checkinDate;

}
