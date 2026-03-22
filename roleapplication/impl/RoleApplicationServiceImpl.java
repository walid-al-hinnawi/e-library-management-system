package com.testingSecurity.beCareful.roleapplication.impl;

import com.testingSecurity.beCareful.common.storage.CvStorageService;
import com.testingSecurity.beCareful.common.mail.CredentialEmailService;
import com.testingSecurity.beCareful.exception.BusinessException;
import com.testingSecurity.beCareful.exception.ErrorCode;
import com.testingSecurity.beCareful.notification.NotificationService;
import com.testingSecurity.beCareful.notification.NotificationType;
import com.testingSecurity.beCareful.role.Role;
import com.testingSecurity.beCareful.roleapplication.*;
import com.testingSecurity.beCareful.roleapplication.audit.ApplicationAuditAction;
import com.testingSecurity.beCareful.roleapplication.audit.ApplicationAuditLog;
import com.testingSecurity.beCareful.roleapplication.audit.ApplicationAuditLogRepository;
import com.testingSecurity.beCareful.roleapplication.request.CreateRoleApplicationRequest;
import com.testingSecurity.beCareful.roleapplication.response.RoleApplicationResponse;
import com.testingSecurity.beCareful.user.User;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleApplicationServiceImpl implements RoleApplicationService {

    private final RoleApplicationRepository repository;
    private final ApplicationAuditLogRepository auditRepository;
    private final CvStorageService cvStorageService;
    private final NotificationService notificationService;
    private final CredentialEmailService credentialEmailService;

    @Override
    @Transactional
    public RoleApplicationResponse create(CreateRoleApplicationRequest request, MultipartFile cvFile) {
        User applicant = getCurrentUser();
        String email = applicant.getEmail().trim().toLowerCase();
        boolean hasPending = repository.existsByEmailIgnoreCaseAndStatus(email, RoleApplicationStatus.PENDING);
        if (hasPending) {
            throw new BusinessException(ErrorCode.ROLE_APPLICATION_ALREADY_PENDING);
        }

        String cvFileName = cvStorageService.storeCv(cvFile);
        String firstName = applicant.getFirstName() == null ? "" : applicant.getFirstName().trim();
        String lastName = applicant.getLastName() == null ? "" : applicant.getLastName().trim();
        String fullName = (firstName + " " + lastName).trim();
        if (fullName.isBlank()) {
            fullName = email;
        }
        RoleApplication entity = RoleApplication.builder()
                .fullName(fullName)
                .email(email)
                .pendingEmail(email)
                .phone(applicant.getPhoneNumber())
                .applicantUser(applicant)
                .desiredRole(RoleApplicationDesiredRole.LIBRARIAN)
                .cvFileName(cvFileName)
                .motivation(request.getMotivation().trim())
                .status(RoleApplicationStatus.PENDING)
                .build();

        try {
            return RoleApplicationMapper.toResponse(repository.save(entity));
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException(ErrorCode.ROLE_APPLICATION_ALREADY_PENDING);
        }
    }

    @Override
    public List<RoleApplicationResponse> list(RoleApplicationStatus status, RoleApplicationDesiredRole desiredRole, LocalDate fromDate, LocalDate toDate) {
        LocalDateTime fromDateTime = fromDate == null ? null : fromDate.atStartOfDay();
        LocalDateTime toDateTime = toDate == null ? null : toDate.atTime(23, 59, 59);
        return repository.search(status, desiredRole, fromDateTime, toDateTime).stream()
                .sorted(Comparator.comparing(RoleApplication::getCreatedDate, Comparator.nullsLast(Comparator.reverseOrder())))
                .map(RoleApplicationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public RoleApplicationResponse markUnderReview(String applicationId) {
        RoleApplication app = getOrThrow(applicationId);
        if (app.getStatus() != RoleApplicationStatus.PENDING) {
            throw new IllegalStateException("Only pending applications can be moved to under review");
        }
        app.setStatus(RoleApplicationStatus.UNDER_REVIEW);
        app.setPendingEmail(null);
        RoleApplication saved = repository.save(app);
        notifyApplicant(saved, "Your role application is now UNDER_REVIEW.");
        return RoleApplicationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RoleApplicationResponse approve(String applicationId, String loginEmail, String temporaryPassword) {
        RoleApplication app = getOrThrow(applicationId);
        if (app.getStatus() != RoleApplicationStatus.PENDING && app.getStatus() != RoleApplicationStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Only pending or under-review applications can be approved");
        }

        User reviewer = getCurrentUser();
        if (app.getDesiredRole() == RoleApplicationDesiredRole.ADMIN && !hasRole(reviewer, "ROLE_SUPER_ADMIN")) {
            throw new SecurityException("Only SUPER_ADMIN can approve ADMIN applications");
        }

        app.setStatus(RoleApplicationStatus.APPROVED);
        app.setPendingEmail(null);
        app.setReviewedBy(reviewer);
        app.setReviewedAt(LocalDateTime.now());
        app.setRejectionReason(null);
        RoleApplication saved = repository.save(app);
        String auditNote = "Approved by admin";
        boolean emailSent = true;
        if (loginEmail != null && !loginEmail.isBlank() && temporaryPassword != null && !temporaryPassword.isBlank()) {
            emailSent = credentialEmailService.sendLibrarianCredentials(loginEmail.trim(), loginEmail.trim(), temporaryPassword.trim());
            if (!emailSent) {
                auditNote = "Approved by admin (credentials email failed)";
            }
        }
        audit(saved, ApplicationAuditAction.APPROVED, auditNote, reviewer);
        String message = "Your role application was APPROVED.";
        if (loginEmail != null && !loginEmail.isBlank() && temporaryPassword != null && !temporaryPassword.isBlank()) {
            message = message + " Login email: " + loginEmail.trim() + ". Temporary password: " + temporaryPassword.trim();
            if (!emailSent) {
                message = message + " Email sending failed, please contact support.";
            }
        }
        notifyApplicant(saved, message);
        return RoleApplicationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RoleApplicationResponse reject(String applicationId, String rejectionReason) {
        RoleApplication app = getOrThrow(applicationId);
        if (app.getStatus() != RoleApplicationStatus.PENDING && app.getStatus() != RoleApplicationStatus.UNDER_REVIEW) {
            throw new IllegalStateException("Only pending or under-review applications can be rejected");
        }
        User reviewer = getCurrentUser();
        app.setStatus(RoleApplicationStatus.REJECTED);
        app.setPendingEmail(null);
        app.setReviewedBy(reviewer);
        app.setReviewedAt(LocalDateTime.now());
        app.setRejectionReason(rejectionReason == null ? null : rejectionReason.trim());
        RoleApplication saved = repository.save(app);
        audit(saved, ApplicationAuditAction.REJECTED, app.getRejectionReason(), reviewer);
        String reason = saved.getRejectionReason() == null ? "" : (" Reason: " + saved.getRejectionReason());
        notifyApplicant(saved, "Your role application was REJECTED." + reason);
        return RoleApplicationMapper.toResponse(saved);
    }

    @Override
    public Resource loadCv(String applicationId) {
        RoleApplication app = getOrThrow(applicationId);
        Resource resource = cvStorageService.loadAsResource(app.getCvFileName());
        if (resource == null || !resource.exists()) {
            throw new EntityNotFoundException("CV file not found");
        }
        return resource;
    }

    @Override
    public RoleApplicationResponse myLatest() {
        User current = getCurrentUser();
        return repository.findTopByApplicantUserIdOrderByCreatedDateDesc(current.getId())
                .or(() -> repository.findTopByEmailIgnoreCaseOrderByCreatedDateDesc(current.getEmail()))
                .map(RoleApplicationMapper::toResponse)
                .orElse(null);
    }

    private RoleApplication getOrThrow(String id) {
        return repository.findById(id).orElseThrow(() -> new EntityNotFoundException("Application not found"));
    }

    private void audit(RoleApplication app, ApplicationAuditAction action, String note, User reviewer) {
        auditRepository.save(ApplicationAuditLog.builder()
                .application(app)
                .action(action)
                .performedBy(reviewer)
                .timestamp(LocalDateTime.now())
                .note(note)
                .build());
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new SecurityException("Unauthorized reviewer");
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof User user) {
            return user;
        }
        if (principal instanceof UserDetails) {
            throw new SecurityException("Unauthorized reviewer");
        }
        throw new SecurityException("Unauthorized reviewer");
    }

    private boolean hasRole(User user, String roleName) {
        if (user.getRoles() == null) return false;
        return user.getRoles().stream().map(Role::getName).anyMatch(roleName::equals);
    }

    private void notifyApplicant(RoleApplication application, String message) {
        if (application.getApplicantUser() == null || application.getApplicantUser().getId() == null) {
            return;
        }
        notificationService.createNotification(
                application.getApplicantUser().getId(),
                NotificationType.BOOK_RETURNED,
                message
        );
    }
}
