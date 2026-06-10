package com.newapi.payment.entity;


import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import com.newapi.payment.entity.enums.PayStatusEnum;
import com.newapi.yzjs.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.format.annotation.DateTimeFormat;


import java.util.Date;

/**
 * 预存款充值记录
 *
 * @author pikachu
 * @since 2020-02-25 14:10:16
 */
@Data
@TableName("token_recharge")
@Schema(description= "预存款充值记录")
@AllArgsConstructor
@NoArgsConstructor
public class Recharge extends BaseEntity {

    private static final long serialVersionUID = -1529240544327161096L;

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

    @Schema(description= "充值订单编号")
    private String rechargeSn;

    @Schema(description= "用户id")
    private String userId;

    @Schema(description= "用户名称")
    private String userName;


    @Schema(description= "充值金额")
    private Double rechargeMoney;

    @Schema(description= "充值方式，如：支付宝，微信")
    private String rechargeWay;

    @Schema(description= "支付状态")
    private String payStatus;

    @Schema(description= "支付插件id")
    private String paymentPluginId;

    @Schema(description= "第三方流水")
    private String receivableNo;

    @Schema(description= "支付时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;


    /**
     * 构建充值账单信息
     *
     * @param rechargeSn 充值订单号
     * @param userId   会员id
     * @param userName 会员名称
     * @param money      充值金额
     */
    public Recharge(String rechargeSn, String userId, String userName, Double money) {
        this.rechargeSn = rechargeSn;
        this.userId = userId;
        this.userName = userName;
        this.rechargeMoney = money;
        this.payStatus = PayStatusEnum.UNPAID.name();

    }

}