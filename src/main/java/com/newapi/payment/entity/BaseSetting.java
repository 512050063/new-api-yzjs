package com.newapi.payment.entity;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

/**
 * 基础设置
 *
 * @author Chopper
 * @since 2020/11/17 7:58 下午
 */
@Data
public class BaseSetting implements Serializable {

    private static final long serialVersionUID = -3138023944444671722L;

    @Schema(description= "站点名称")
    private String siteName;

    @Schema(description= "站点地址")
    private String staticPageAddress;

    @Schema(description= "wap站点地址")
    private String staticPageWapAddress;
}
