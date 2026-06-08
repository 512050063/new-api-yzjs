package com.newapi.payment.entity;


import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import com.newapi.yzjs.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 预存款日志实体
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
@Data
@TableName("token_wallet_log")
@Schema(description= "钱包变动日志")
@NoArgsConstructor
public class WalletLog extends BaseEntity {

    private static final long serialVersionUID = -1599270544927161096L;

    @Schema(description= "会员id")
    private String userId;

    @Schema(description= "会员名称")
    private String userName;

    @Schema(description= "金额")
    private Double money;

    /**
     * @see DepositServiceTypeEnum
     */
    @Schema(description= "业务类型")
    private String serviceType;

    @Schema(description= "日志明细")
    private String detail;


    @CreatedBy
    @TableField(fill = FieldFill.INSERT)
    @Schema(description= "创建者", hidden = true)
    private String createBy;

    @CreatedDate
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @Schema(description= "创建时间", hidden = true)
    private Date createTime;

}