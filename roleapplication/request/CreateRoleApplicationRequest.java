package com.testingSecurity.beCareful.roleapplication.request;

import com.testingSecurity.beCareful.roleapplication.RoleApplicationDesiredRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateRoleApplicationRequest {

    @NotNull
    private RoleApplicationDesiredRole desiredRole;

    @NotBlank
    @Size(max = 2000)
    private String motivation;
}
