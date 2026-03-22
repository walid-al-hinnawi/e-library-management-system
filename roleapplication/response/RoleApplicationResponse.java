package com.testingSecurity.beCareful.roleapplication.response;

import com.testingSecurity.beCareful.roleapplication.RoleApplicationDesiredRole;
import com.testingSecurity.beCareful.roleapplication.RoleApplicationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class RoleApplicationResponse {
    private String id;
    private String fullName;
    private String email;
    private String phone;
    private RoleApplicationDesiredRole desiredRole;
    private String motivation;
    private RoleApplicationStatus status;
    private String reviewedByUserId;
    private LocalDateTime reviewedAt;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private String cvDownloadUrl;
}
