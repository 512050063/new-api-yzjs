package com.newapi.yzjs.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "CheckinVo", description = "签到视图对象")
public class CheckinVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "签到ID")
    private Long id;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "签到日期")
    private String checkinDate;

    @Schema(description = "奖励配额")
    private Integer quotaAwarded;

    @Schema(description = "创建时间")
    private Date createdAt;

}
