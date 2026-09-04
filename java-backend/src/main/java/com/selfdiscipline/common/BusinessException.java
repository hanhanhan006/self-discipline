package com.selfdiscipline.common;

/**
 * 自定义业务异常
 * 用于业务逻辑校验失败时抛出，与系统异常区分开
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
