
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
import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(name = "UserQuotaDataVo", description = "用户配额数据视图对象")
public class UserQuotaDataVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "配额数据列表")
    private List<QuotaDataItemVo> data;

    @Data
    @SuperBuilder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(name = "QuotaDataItemVo", description = "配额数据项视图对象")
    public static class QuotaDataItemVo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "时间戳")
        private Long timestamp;

        @Schema(description = "配额使用量")
        private Integer quota;

        @Schema(description = "模型名称")
        private String modelName;
    }
}

