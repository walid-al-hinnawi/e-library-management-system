package com.testingSecurity.beCareful.roleapplication.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RejectRoleApplicationRequest {

    @NotBlank
    @Size(max = 500)
    private String rejectionReason;
}
