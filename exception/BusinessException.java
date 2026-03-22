package com.testingSecurity.beCareful.exception;


import lombok.Getter;



@Getter

public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;
    private final Object[] arguments;

    public BusinessException(ErrorCode errorCode, Object... arguments) {
        super(getFormatterMessage(errorCode, arguments));
        this.errorCode = errorCode;
        this.arguments = arguments;
    }

    private static String getFormatterMessage(final ErrorCode errorCode, Object[] arguments) {
        if (arguments != null && arguments.length >0) {
            return String.format(errorCode.getDefaultMessage(), arguments);
        }
        return errorCode.getDefaultMessage();
    }


}
