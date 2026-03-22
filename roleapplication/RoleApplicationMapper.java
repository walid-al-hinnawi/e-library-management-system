package com.testingSecurity.beCareful.roleapplication;

import com.testingSecurity.beCareful.roleapplication.response.RoleApplicationResponse;
import lombok.experimental.UtilityClass;

@UtilityClass
public class RoleApplicationMapper {

    public RoleApplicationResponse toResponse(RoleApplication entity) {
        return RoleApplicationResponse.builder()
                .id(entity.getId())
                .fullName(entity.getFullName())
                .email(entity.getEmail())
                .phone(entity.getPhone())
                .desiredRole(entity.getDesiredRole())
                .motivation(entity.getMotivation())
                .status(entity.getStatus())
                .reviewedByUserId(entity.getReviewedBy() != null ? entity.getReviewedBy().getId() : null)
                .reviewedAt(entity.getReviewedAt())
                .rejectionReason(entity.getRejectionReason())
                .createdAt(entity.getCreatedDate())
                .cvDownloadUrl("/api/v1/library/applications/" + entity.getId() + "/cv")
                .build();
    }
}
