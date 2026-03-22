package com.testingSecurity.beCareful.common.sms;

public interface SmsService {
    boolean sendVerificationCode(String phoneNumber, String code);
}
