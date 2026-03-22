package com.testingSecurity.beCareful.auth.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;


@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AuthenticationRequest {

    @NotBlank(message = "VALIDATION.AUTHENTICATION.EMAIL.NOT_BLANK")
    @Email(message = "VALIDATION.AUTHENTICATION.EMAIL_FORMAT")
    @Schema(example = "walid@mail.com")
    private String email;
    @NotBlank(message = "VALIDATION.AUTHENTICATION.EMAIL_NOT_BLANK")
    @Schema(example = "PASSWORD")
    private String password;

}
