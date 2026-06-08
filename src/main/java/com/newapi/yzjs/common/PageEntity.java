package com.newapi.yzjs.common;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author LuHengGuang
 * @since 2025-03-19 下午3:11
 * @description 分页实体
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PageEntity<T> implements Serializable {

    @Schema(description = "页码")
    private int pageNum = 1;

    @Schema(description = "当前页条数")
    private int pageSize = 10;

    @Schema(description = "数据体")
    private T entity;

}