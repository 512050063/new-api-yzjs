package com.newapi.yzjs.entity.dto;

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
@Schema(name = "OptionDto", description = "配置数据传输对象")
public class OptionDto implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "配置键")
    private String key;

    @Schema(description = "配置值")
    private String value;

}
