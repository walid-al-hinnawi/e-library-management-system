package com.testingSecurity.beCareful.roleapplication.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveRoleApplicationRequest {

    @NotBlank
    @Email
    @Size(max = 160)
    private String loginEmail;

    @NotBlank
    @Size(max = 120)
    private String temporaryPassword;
}
