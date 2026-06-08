
package com.newapi.yzjs.constant;

public enum ResponseCode {

    SUCCESS(200, "Success"),
    BAD_REQUEST(400, "Bad Request"),
    UNAUTHORIZED(401, "Unauthorized"),
    FORBIDDEN(403, "Forbidden"),
    NOT_FOUND(404, "Not Found"),
    INTERNAL_SERVER_ERROR(500, "Internal Server Error"),

    PARAM_ERROR(10001, "Parameter Error"),
    USER_NOT_EXIST(10002, "User Not Exist"),
    USER_ALREADY_EXIST(10003, "User Already Exist"),
    USER_PASSWORD_ERROR(10004, "Password Error"),
    USER_DISABLED(10005, "User Disabled"),
    USER_NOT_LOGIN(10006, "User Not Login"),
    USER_TOKEN_EXPIRED(10007, "Token Expired"),
    USER_TOKEN_INVALID(10008, "Token Invalid"),
    USER_NO_PERMISSION(10009, "No Permission"),
    USER_EMAIL_VERIFICATION_REQUIRED(10010, "Email Verification Required"),
    USER_EMAIL_ALREADY_VERIFIED(10011, "Email Already Verified"),
    USER_EMAIL_CODE_ERROR(10012, "Email Code Error"),
    USER_EMAIL_CODE_EXPIRED(10013, "Email Code Expired"),
    USER_EMAIL_SEND_FAILED(10014, "Email Send Failed"),

    CHANNEL_NOT_EXIST(20001, "Channel Not Exist"),
    CHANNEL_DISABLED(20002, "Channel Disabled"),
    CHANNEL_TYPE_ERROR(20003, "Channel Type Error"),
    CHANNEL_KEY_ERROR(20004, "Channel Key Error"),

    TOKEN_NOT_EXIST(30001, "Token Not Exist"),
    TOKEN_DISABLED(30002, "Token Disabled"),
    TOKEN_EXPIRED(30003, "Token Expired"),
    TOKEN_EXHAUSTED(30004, "Token Exhausted"),
    TOKEN_QUOTA_NOT_ENOUGH(30005, "Token Quota Not Enough"),

    REDEMPTION_CODE_NOT_EXIST(40001, "Redemption Code Not Exist"),
    REDEMPTION_CODE_USED(40002, "Redemption Code Already Used"),
    REDEMPTION_CODE_EXPIRED(40003, "Redemption Code Expired"),
    REDEMPTION_CODE_DISABLED(40004, "Redemption Code Disabled"),

    TOP_UP_NOT_EXIST(50001, "Top Up Not Exist"),
    TOP_UP_FAILED(50002, "Top Up Failed"),
    TOP_UP_EXPIRED(50003, "Top Up Expired"),

    RATE_LIMIT(60001, "Rate Limit Exceeded"),
    CONCURRENT_LIMIT(60002, "Concurrent Limit Exceeded"),

    SYSTEM_ERROR(90001, "System Error"),
    SYSTEM_BUSY(90002, "System Busy"),
    SYSTEM_MAINTENANCE(90003, "System Maintenance");

    private final int code;
    private final String message;

    ResponseCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
