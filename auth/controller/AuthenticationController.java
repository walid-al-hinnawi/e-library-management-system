package com.testingSecurity.beCareful.auth.controller;


import com.testingSecurity.beCareful.auth.impl.AuthenticationServiceImpl;
import com.testingSecurity.beCareful.auth.request.AuthenticationRequest;
import com.testingSecurity.beCareful.auth.request.ForgotPasswordRequest;
import com.testingSecurity.beCareful.auth.request.ResendVerificationRequest;
import com.testingSecurity.beCareful.auth.request.RefreshRequest;
import com.testingSecurity.beCareful.auth.request.RegistrationRequest;
import com.testingSecurity.beCareful.auth.request.ResetPasswordRequest;
import com.testingSecurity.beCareful.auth.request.VerifyCodeRequest;
import com.testingSecurity.beCareful.auth.response.AuthenticationResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/library/auth")
@Tag(name = "Authentication", description = "Authentication API")
public class AuthenticationController {
    private final AuthenticationServiceImpl authenticationService;

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@RequestBody @Valid final AuthenticationRequest request)  {
        return ResponseEntity.ok(this.authenticationService.login(request));
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody @Valid final RegistrationRequest request) {
        authenticationService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@RequestBody @Valid VerifyCodeRequest request) {
        authenticationService.verifyEmail(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-phone")
    public ResponseEntity<Void> verifyPhone(@RequestBody @Valid VerifyCodeRequest request) {
        authenticationService.verifyPhone(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/resend-email-code")
    public ResponseEntity<Void> resendEmailCode(@RequestBody @Valid ResendVerificationRequest request) {
        authenticationService.resendEmailCode(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/resend-phone-code")
    public ResponseEntity<Void> resendPhoneCode(@RequestBody @Valid ResendVerificationRequest request) {
        authenticationService.resendPhoneCode(request);
        return ResponseEntity.noContent().build();
    }


    @PostMapping("/refresh")
    public ResponseEntity<AuthenticationResponse> refresh (@RequestBody @Valid final RefreshRequest request)  {

        return ResponseEntity.ok(this.authenticationService.refreshToken(request));
    }

    @PostMapping("/forgot-password/request")
    public ResponseEntity<Void> requestForgotPassword(@RequestBody @Valid ForgotPasswordRequest request) {
        authenticationService.requestPasswordReset(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/forgot-password/confirm")
    public ResponseEntity<Void> confirmForgotPassword(@RequestBody @Valid ResetPasswordRequest request) {
        authenticationService.confirmPasswordReset(request);
        return ResponseEntity.noContent().build();
    }
    
}
