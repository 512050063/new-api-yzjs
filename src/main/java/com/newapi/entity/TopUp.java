package com.newapi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

@Data
@TableName("top_ups")
public class TopUp implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("amount")
    private Long amount;

    @TableField("money")
    private Double money;

    @TableField("trade_no")
    private String tradeNo;

    @TableField("payment_method")
    private String paymentMethod;

    @TableField("payment_provider")
    private String paymentProvider;

    @TableField("create_time")
    private Long createTime;

    @TableField("complete_time")
    private Long completeTime;

    @TableField("status")
    private String status;
}
