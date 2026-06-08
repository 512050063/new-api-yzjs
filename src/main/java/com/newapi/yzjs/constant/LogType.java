package com.newapi.yzjs.constant;

/**
 * 日志类型常量
 */
public final class LogType {
    private LogType() {}

    /** 未知类型 */
    public static final int UNKNOWN = 0;
    /** 充值 */
    public static final int TOPUP = 1;
    /** 消费 */
    public static final int CONSUME = 2;
    /** 管理操作 */
    public static final int MANAGE = 3;
    /** 系统 */
    public static final int SYSTEM = 4;
    /** 错误 */
    public static final int ERROR = 5;
    /** 退款 */
    public static final int REFUND = 6;

    /**
     * 判断日志类型是否有效
     */
    public static boolean isValid(int type) {
        return type >= UNKNOWN && type <= REFUND;
    }

    /**
     * 获取日志类型的描述
     */
    public static String getDescription(int type) {
        switch (type) {
            case UNKNOWN:
                return "未知";
            case TOPUP:
                return "充值";
            case CONSUME:
                return "消费";
            case MANAGE:
                return "管理";
            case SYSTEM:
                return "系统";
            case ERROR:
                return "错误";
            case REFUND:
                return "退款";
            default:
                return "未知";
        }
    }
}
