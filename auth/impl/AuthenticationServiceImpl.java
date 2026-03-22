package com.testingSecurity.beCareful.auth.impl;

import com.testingSecurity.beCareful.auth.AuthenticationService;
import com.testingSecurity.beCareful.auth.request.AuthenticationRequest;
import com.testingSecurity.beCareful.auth.request.ForgotPasswordRequest;
import com.testingSecurity.beCareful.auth.request.ResendVerificationRequest;
import com.testingSecurity.beCareful.auth.request.RefreshRequest;
import com.testingSecurity.beCareful.auth.request.RegistrationRequest;
import com.testingSecurity.beCareful.auth.request.ResetPasswordRequest;
import com.testingSecurity.beCareful.auth.request.VerifyCodeRequest;
import com.testingSecurity.beCareful.auth.response.AuthenticationResponse;
import com.testingSecurity.beCareful.auth.verification.VerificationChannel;
import com.testingSecurity.beCareful.auth.verification.VerificationCode;
import com.testingSecurity.beCareful.auth.verification.VerificationCodeRepository;
import com.testingSecurity.beCareful.auth.verification.VerificationPurpose;
import com.testingSecurity.beCareful.common.mail.CredentialEmailService;
import com.testingSecurity.beCareful.exception.BusinessException;
import com.testingSecurity.beCareful.exception.ErrorCode;
import com.testingSecurity.beCareful.role.Role;
import com.testingSecurity.beCareful.role.RoleRepository;
import com.testingSecurity.beCareful.security.JwtService;
import com.testingSecurity.beCareful.user.User;
import com.testingSecurity.beCareful.user.UserMapper;
import com.testingSecurity.beCareful.user.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthenticationServiceImpl implements AuthenticationService {

    private static final int CODE_EXP_MINUTES = 10;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;
    private final CredentialEmailService credentialEmailService;
    private final VerificationCodeRepository verificationCodeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public AuthenticationResponse login(AuthenticationRequest request) {
        final Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        if (!(auth.getPrincipal() instanceof UserDetails userDetails)) {
            throw new BusinessException(ErrorCode.AUTHENTICATION_FAILED);
        }

        User user = userRepository.findByEmailIgnoreCase(userDetails.getUsername())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (!user.isEmailVerified()) {
            throw new BusinessException(ErrorCode.ACCOUNT_NOT_VERIFIED);
        }

        final String token = this.jwtService.generateAccessToken(userDetails.getUsername());
        final String refreshToken = this.jwtService.generateRefreshToken(userDetails.getUsername());

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return AuthenticationResponse.builder()
                .accessToken(token)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .roles(roles)
                .build();
    }

    @Override
    @Transactional
    public void register(RegistrationRequest request) {
        checkUserEmail(request.getEmail());
        checkUserPhoneNumber(request.getPhoneNumber());
        checkUserPassword(request.getPassword(), request.getConfirmPassword());

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseThrow(() -> new EntityNotFoundException("ROLE_USER not found"));

        User user = userMapper.toUser(request);
        user.setEmail(user.getEmail().trim().toLowerCase());
        user.setPhoneNumber(user.getPhoneNumber().trim());
        user.setEmailVerified(false);
        user.setPhoneVerified(true);
        user.setEnabled(true);
        user.setRoles(List.of(userRole));

        userRepository.save(user);

        String emailCode = createEmailCode(user, VerificationPurpose.SIGNUP);
        boolean sent = credentialEmailService.sendVerificationCode(user.getEmail(), emailCode);
        if (!sent) {
            log.warn("Verification email was not sent for {}", user.getEmail());
        }
    }

    @Override
    public AuthenticationResponse refreshToken(final RefreshRequest request) {
        final String newAccessToken = this.jwtService.refreshToken(request.getRefreshToken());
        return AuthenticationResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(request.getRefreshToken())
                .tokenType("Bearer")
                .build();
    }

    @Override
    @Transactional
    public void verifyEmail(VerifyCodeRequest request) {
        String email = normalizeEmail(request.getEmail());

        VerificationCode verificationCode = verificationCodeRepository
                .findTopByEmailIgnoreCaseAndChannelAndPurposeAndUsedFalseOrderByCreatedAtDesc(
                        email, VerificationChannel.EMAIL, VerificationPurpose.SIGNUP
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.VERIFICATION_CODE_INVALID));

        validateCodeAndExpiry(verificationCode, request.getCode());

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        user.setEmailVerified(true);
        userRepository.save(user);

        verificationCode.setUsed(true);
        verificationCodeRepository.save(verificationCode);
    }

    @Override
    @Transactional
    public void verifyPhone(VerifyCodeRequest request) {
        // Phone verification flow intentionally disabled for now.
    }

    @Override
    @Transactional
    public void resendEmailCode(ResendVerificationRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        if (user.isEmailVerified()) {
            return;
        }

        String code = createEmailCode(user, VerificationPurpose.SIGNUP);
        boolean sent = credentialEmailService.sendVerificationCode(user.getEmail(), code);
        if (!sent) {
            log.warn("Verification email resend failed for {}", user.getEmail());
        }
    }

    @Override
    @Transactional
    public void resendPhoneCode(ResendVerificationRequest request) {
        // Phone verification flow intentionally disabled for now.
    }

    @Override
    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request) {
        String email = normalizeEmail(request.getEmail());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        String resetCode = createEmailCode(user, VerificationPurpose.PASSWORD_RESET);
        boolean sent = credentialEmailService.sendPasswordResetCode(user.getEmail(), resetCode);
        if (!sent) {
            log.warn("Password reset email failed for {}", user.getEmail());
        }
    }

    @Override
    @Transactional
    public void confirmPasswordReset(ResetPasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_MISMATCH);
        }

        String email = normalizeEmail(request.getEmail());

        VerificationCode verificationCode = verificationCodeRepository
                .findTopByEmailIgnoreCaseAndChannelAndPurposeAndUsedFalseOrderByCreatedAtDesc(
                        email, VerificationChannel.EMAIL, VerificationPurpose.PASSWORD_RESET
                )
                .orElseThrow(() -> new BusinessException(ErrorCode.VERIFICATION_CODE_INVALID));

        validateCodeAndExpiry(verificationCode, request.getCode());

        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        verificationCode.setUsed(true);
        verificationCodeRepository.save(verificationCode);
    }

    private void checkUserEmail(String email) {
        final boolean emailExists = this.userRepository.existsByEmailIgnoreCase(normalizeEmail(email));
        if (emailExists) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }
    }

    private void checkUserPhoneNumber(String phoneNumber) {
        final boolean phoneNumberExists = this.userRepository.existsByPhoneNumber(phoneNumber.trim());
        if (phoneNumberExists) {
            throw new BusinessException(ErrorCode.PHONE_NUMBER_ALREADY_EXISTS);
        }
    }

    private void checkUserPassword(String password, final String confirmPassword) {
        if (password == null || !password.equals(confirmPassword)) {
            throw new BusinessException(ErrorCode.PASSWORD_MISMATCH);
        }
    }

    private String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }

    private String createEmailCode(User user, VerificationPurpose purpose) {
        verificationCodeRepository.deleteByEmailIgnoreCaseAndChannelAndPurposeAndUsedFalse(
                user.getEmail(),
                VerificationChannel.EMAIL,
                purpose
        );

        String code = generateCode();
        VerificationCode verificationCode = VerificationCode.builder()
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .channel(VerificationChannel.EMAIL)
                .purpose(purpose)
                .code(code)
                .createdAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(CODE_EXP_MINUTES))
                .used(false)
                .build();
        verificationCodeRepository.save(verificationCode);
        return code;
    }

    private void validateCodeAndExpiry(VerificationCode verificationCode, String inputCode) {
        if (verificationCode.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException(ErrorCode.VERIFICATION_CODE_EXPIRED);
        }

        if (!verificationCode.getCode().equals(inputCode)) {
            throw new BusinessException(ErrorCode.VERIFICATION_CODE_INVALID);
        }
    }

    private String generateCode() {
        int number = 100000 + RANDOM.nextInt(900000);
        return String.valueOf(number);
    }
}
