package com.testingSecurity.beCareful.auth;

import com.testingSecurity.beCareful.auth.request.AuthenticationRequest;
import com.testingSecurity.beCareful.auth.request.ForgotPasswordRequest;
import com.testingSecurity.beCareful.auth.request.ResendVerificationRequest;
import com.testingSecurity.beCareful.auth.request.RefreshRequest;
import com.testingSecurity.beCareful.auth.request.RegistrationRequest;
import com.testingSecurity.beCareful.auth.request.ResetPasswordRequest;
import com.testingSecurity.beCareful.auth.request.VerifyCodeRequest;
import com.testingSecurity.beCareful.auth.response.AuthenticationResponse;

public interface AuthenticationService {

    AuthenticationResponse login(AuthenticationRequest request) throws Exception;

    void register(RegistrationRequest request);

    AuthenticationResponse refreshToken(RefreshRequest request) throws Exception;

    void verifyEmail(VerifyCodeRequest request);

    void verifyPhone(VerifyCodeRequest request);

    void resendEmailCode(ResendVerificationRequest request);

    void resendPhoneCode(ResendVerificationRequest request);

    void requestPasswordReset(ForgotPasswordRequest request);

    void confirmPasswordReset(ResetPasswordRequest request);

}
