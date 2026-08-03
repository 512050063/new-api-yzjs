
package com.newapi.yzjs.entity.dto;

import com.newapi.yzjs.enums.ModelCategoryEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PricingContext implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long inputTokens;

    private Long outputTokens;

    private Long outputSeconds;

    private Integer imageWidth;

    private Integer imageHeight;

    private Integer videoWidth;

    private Integer videoHeight;

    private Long videoSeconds;

    private ModelCategoryEnum modelCategory;

    private boolean isPreEstimate;

    private Long maxOutputTokens;

    private Long maxOutputSeconds;

    private String resolution;

    private Long inputImageCount;

    private Long outputImageCount;

}
