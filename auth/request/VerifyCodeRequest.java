package com.testingSecurity.beCareful.auth.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class VerifyCodeRequest {

    @NotBlank(message = "VALIDATION.REGISTRATION.EMAIL.NOT_BLANK")
    @Email(message = "VALIDATION.REGISTRATION.EMAIL.FORMAT")
    private String email;

    @NotBlank(message = "VALIDATION.VERIFICATION.CODE.NOT_BLANK")
    @Pattern(regexp = "^[0-9]{6}$", message = "VALIDATION.VERIFICATION.CODE.PATTERN")
    private String code;
}
