package com.testingSecurity.beCareful.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;


@Getter
public enum ErrorCode {

    USER_NOT_FOUND("USER NOT FOUND ", "User not found", HttpStatus.NOT_FOUND),
    CHANGE_PASSWORD_MISMATCH("CHANGE PASSWORD MISMATCH","current password and new password are not same" , HttpStatus.BAD_REQUEST),
    INVALID_CURRENT_PASSWORD("CURRENT PASSWORD IS NOT VALID","Current password is not valid" , HttpStatus.BAD_REQUEST),
    USER_ALREADY_DEACTIVATED("USER_ALREADY_DEACTIVATED","This account is already deactivated" , HttpStatus.BAD_REQUEST),
    USER_ALREADY_ACTIVATED("USER ALREADY ACTIVATED","this account is already activated " , HttpStatus.BAD_REQUEST),
    EMAIL_ALREADY_EXISTS("EMAIL ALREADY EXISTS","This account is already exists" , HttpStatus.BAD_REQUEST ),
    PHONE_NUMBER_ALREADY_EXISTS("PHONE NUMBER ALREADY EXISTS","This account is already exists" , HttpStatus.BAD_REQUEST ),
    ACCOUNT_NOT_VERIFIED("ACCOUNT_NOT_VERIFIED","Please verify your email first" , HttpStatus.FORBIDDEN ),
    VERIFICATION_CODE_INVALID("VERIFICATION_CODE_INVALID","Verification code is invalid" , HttpStatus.BAD_REQUEST ),
    VERIFICATION_CODE_EXPIRED("VERIFICATION_CODE_EXPIRED","Verification code is expired" , HttpStatus.BAD_REQUEST ),
    VERIFICATION_SEND_FAILED("VERIFICATION_SEND_FAILED","Failed to send verification code" , HttpStatus.INTERNAL_SERVER_ERROR ),
    ROLE_APPLICATION_ALREADY_PENDING("ROLE_APPLICATION_ALREADY_PENDING","You already have a pending application" , HttpStatus.BAD_REQUEST ),
    PASSWORD_MISMATCH("PASSWORD MISMATCH","Passwords don't match" , HttpStatus.BAD_REQUEST ),
    AUTHENTICATION_FAILED("NOT VALID AUTHENTICATION","authentication failed" , HttpStatus.BAD_REQUEST ),
    ERROR_USER_DISABLED("ERR_USER)DISABLED", "User disabled" , HttpStatus.BAD_REQUEST ),
    BAD_CREDENTIALS("BAD_CREDENTIALS", "Bad user credentials" , HttpStatus.BAD_REQUEST ),
    USER_NAME_NOT_FOUND("USER NOT FOUND ", "User not found" , HttpStatus.NOT_FOUND),
    INTERNAL_EXCEPTION("INTERNAL EXCEPTION", "Internal error" , HttpStatus.INTERNAL_SERVER_ERROR),;


    private final String code;
    private final String defaultMessage;
    private final HttpStatus Status;

//i18n/ i10n
    ErrorCode(String code, String defaultMessage, HttpStatus Status) {
        this.code = code;
        this.defaultMessage = defaultMessage;
        this.Status = Status;
    }
}
