package com.testingSecurity.beCareful.roleapplication;

import com.testingSecurity.beCareful.roleapplication.request.CreateRoleApplicationRequest;
import com.testingSecurity.beCareful.roleapplication.response.RoleApplicationResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public interface RoleApplicationService {
    RoleApplicationResponse create(CreateRoleApplicationRequest request, MultipartFile cvFile);

    List<RoleApplicationResponse> list(RoleApplicationStatus status,
                                       RoleApplicationDesiredRole desiredRole,
                                       LocalDate fromDate,
                                       LocalDate toDate);

    RoleApplicationResponse markUnderReview(String applicationId);

    RoleApplicationResponse approve(String applicationId, String loginEmail, String temporaryPassword);

    RoleApplicationResponse reject(String applicationId, String rejectionReason);

    Resource loadCv(String applicationId);

    RoleApplicationResponse myLatest();
}
