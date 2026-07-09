package com.newapi.payment.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.newapi.payment.entity.enums.PayStatusEnum;
import com.newapi.yzjs.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedBy;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("token_recharge")
@Schema(description = "充值记录")
@AllArgsConstructor
@NoArgsConstructor
public class Recharge extends BaseEntity {

    private static final long serialVersionUID = -1529240544327161096L;

    @CreatedBy
    @TableField("create_by")
    private String createBy;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("create_time")
    private Date createTime;

    @TableField("recharge_sn")
    private String rechargeSn;

    @TableField("user_id")
    private String userId;

    @TableField("user_name")
    private String userName;

    @TableField("recharge_money")
    private Double rechargeMoney;

    @TableField("recharge_way")
    private String rechargeWay;

    @TableField("pay_status")
    private String payStatus;

    @TableField("payment_plugin_id")
    private String paymentPluginId;

    @TableField("receivable_no")
    private String receivableNo;

    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("pay_time")
    private Date payTime;

    private String reason;

    public Recharge(String rechargeSn, String userId, String userName, Double money) {
        this.rechargeSn = rechargeSn;
        this.userId = userId;
        this.userName = userName;
        this.rechargeMoney = money;
        this.payStatus = PayStatusEnum.UNPAID.name();
    }
}
