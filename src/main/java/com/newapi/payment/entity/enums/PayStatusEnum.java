package com.newapi.payment.entity.enums;

/**
 * 订单状态枚举
 *
 * @author Chopper
 * @since 2020/11/17 7:28 下午
 */
public enum PayStatusEnum {

    /**
     * 支付状态
     */
    UNPAID("待付款"),
    PAID("已付款"),
    CANCEL("已取消"),
    REFUNDING("退款中"),
    REFUND("已退款"),
    REFUND_FAIL("退款失败");

    private final String description;

    PayStatusEnum(String description) {
        this.description = description;
    }

    public String description() {
        return this.description;
    }


}
