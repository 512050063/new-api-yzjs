
package com.newapi.yzjs.entity.dto;

import com.newapi.yzjs.enums.ModelCategoryEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Schema(description = "计费上下文参数，用于阶梯定价计算")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PricingContext implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "输入文本 Token 数")
    private Long inputTokens;

    @Schema(description = "输出文本 Token 数")
    private Integer outputTokens;

    @Schema(description = "输出音频秒数（语音模型）")
    private Long outputSeconds;

    @Schema(description = "输入/输出图片宽度像素")
    private Integer imageWidth;

    @Schema(description = "输入/输出图片高度像素")
    private Integer imageHeight;

    @Schema(description = "输入/输出视频宽度像素")
    private Integer videoWidth;

    @Schema(description = "输入/输出视频高度像素")
    private Integer videoHeight;

    @Schema(description = "输入/输出视频时长秒数")
    private Long videoSeconds;

    @Schema(description = "模型品类枚举（text/voice/vision/embedding）")
    private ModelCategoryEnum modelCategory;

    @Schema(description = "是否为预估算（true=请求前估算，false=请求后实算）")
    private boolean isPreEstimate;

    @Schema(description = "最大输出 Token 数上限")
    private Long maxOutputTokens;

    @Schema(description = "最大输出音频秒数上限")
    private Long maxOutputSeconds;

    @Schema(description = "分辨率档位标签（如 standard/hd/超清等）")
    private String resolution;

    @Schema(description = "输入图片张数")
    private Long inputImageCount;

    @Schema(description = "输出图片张数")
    private Long outputImageCount;

    @Schema(description = "缓存写入 Token 数")
    private Long cacheWriteTokens;

    @Schema(description = "缓存读取 Token 数")
    private Long cacheReadTokens;

    @Schema(description = "计费时点（结算/请求时刻），null 时默认当前时间")
    private Date requestTime;

}
