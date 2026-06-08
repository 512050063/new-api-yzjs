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
@Schema(name = "TokenQo", description = "令牌查询对象")
public class TokenQo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "令牌ID")
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "令牌名称")
    private String name;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "令牌组")
    private String group;

    @Schema(description = "搜索关键词")
    private String keyword;

    @Schema(description = "令牌密钥关键词")
    private String tokenKey;

}
