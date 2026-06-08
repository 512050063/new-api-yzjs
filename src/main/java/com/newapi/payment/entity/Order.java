package com.newapi.payment.entity;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import com.newapi.yzjs.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.Optional;

/**
 * 订单
 *
 * @author Chopper
 * @since 2020/11/17 7:30 下午
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("token_order")
@Schema(description= "订单")
@NoArgsConstructor
public class Order extends BaseEntity {


    private static final long serialVersionUID = 2233811628066468683L;
    @Schema(description="订单编号")
    private String sn;

    @Schema(description="交易编号 关联Trade")
    private String tradeSn;

    @Schema(description= "用户ID")
    private String userId;

    @Schema(description= "用户名")
    private String userName;

    /**
     * @see PayStatusEnum
     */
    @Schema(description= "付款状态")
    private String payStatus;


    @Schema(description= "第三方付款流水号")
    private String receivableNo;

    /**
     * @see PaymentMethodEnum
     */
    @Schema(description= "支付方式")
    private String paymentMethod;

    @Schema(description= "支付时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date paymentTime;

    @Schema(description= "总价格")
    private Double flowPrice;

    @Schema(description= "商品价格")
    private Double goodsPrice;

    @Schema(description= "买家订单备注")
    private String remark;

    @Schema(description= "卖家订单备注")
    private String sellerRemark;

    @Schema(description= "订单取消原因")
    private String cancelReason;

    @Schema(description= "完成时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date completeTime;

    @Schema(description= "送货时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    private Date logisticsTime;

    @Schema(description= "支付方式返回的交易号")
    private String payOrderNo;
    /**
     * @see ClientTypeEnum
     */
    @Schema(description= "订单来源")
    private String clientType;

    @Schema(description= "是否需要发票")
    private Boolean needReceipt;

    @Schema(description= "是否为其他订单下的订单，如果是则为依赖订单的sn，否则为空")
    private String parentOrderSn = "";

    @Schema(description= "是否为某订单类型的订单，如果是则为订单类型的id，否则为空")
    private String promotionId;

    /**
     * @see OrderTypeEnum
     */
    @Schema(description= "订单类型")
    private String orderType;

    /**
     * @see OrderPromotionTypeEnum
     */
    @Schema(description= "订单促销类型")
    private String orderPromotionType;

    @Schema(description= "价格价格详情")
    private String priceDetail;

    @Schema(description= "订单是否支持原路退回")
    private Boolean canReturn;


}