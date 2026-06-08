
package com.newapi.yzjs.entity.vo;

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
@Schema(name = "Midjourney日志信息", description = "Midjourney日志信息")
public class MJLogVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "日志ID")
    private Integer id;

    @Schema(description = "状态码")
    private Integer code;

    @Schema(description = "用户ID")
    private Integer userId;

    @Schema(description = "动作")
    private String action;

    @Schema(description = "Midjourney任务ID")
    private String mjId;

    @Schema(description = "提示词")
    private String prompt;

    @Schema(description = "英文提示词")
    private String promptEn;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "状态")
    private String state;

    @Schema(description = "提交时间")
    private Long submitTime;

    @Schema(description = "开始时间")
    private Long startTime;

    @Schema(description = "完成时间")
    private Long finishTime;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "视频URL")
    private String videoUrl;

    @Schema(description = "视频URLs")
    private String videoUrls;

    @Schema(description = "任务状态")
    private String status;

    @Schema(description = "进度")
    private String progress;

    @Schema(description = "失败原因")
    private String failReason;

    @Schema(description = "渠道ID")
    private Integer channelId;

    @Schema(description = "消耗配额")
    private Integer quota;

    @Schema(description = "按钮信息")
    private String buttons;

    @Schema(description = "属性信息")
    private String properties;

}
