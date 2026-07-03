package com.newapi.yzjs.exception;

import com.newapi.yzjs.constant.ResponseCode;
import com.newapi.exception.BusinessException;

public class JwtAuthenticationException extends BusinessException {
    public JwtAuthenticationException(String message) {
        super(ResponseCode.USER_TOKEN_INVALID, message);
    }

    public JwtAuthenticationException(ResponseCode responseCode) {
        super(responseCode);
    }

    public JwtAuthenticationException(ResponseCode responseCode, String message) {
        super(responseCode, message);
    }
}
