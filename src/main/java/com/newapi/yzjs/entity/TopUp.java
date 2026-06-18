package com.newapi.yzjs.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
@TableName("top_ups")
@Schema(description = "充值记录")
public class TopUp implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "充值ID")
    private Long id;

    @TableField("user_id")
    @Schema(description = "用户ID")
    private Long userId;

    @TableField("amount")
    @Schema(description = "金额")
    private Long amount;

    @TableField("money")
    @Schema(description = "钱")
    private Double money;

    @TableField("trade_no")
    @Schema(description = "交易号")
    private String tradeNo;

    @TableField("payment_method")
    @Schema(description = "支付方式")
    private String paymentMethod;

    @TableField("payment_provider")
    @Schema(description = "支付提供商")
    private String paymentProvider;

    @TableField("create_time")
    @Schema(description = "创建时间")
    private Date createTime;

    @TableField("complete_time")
    @Schema(description = "完成时间")
    private Date completeTime;

    @TableField("status")
    @Schema(description = "状态")
    private String status;
}
