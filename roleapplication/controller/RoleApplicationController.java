package com.testingSecurity.beCareful.roleapplication.controller;

import com.testingSecurity.beCareful.roleapplication.RoleApplicationDesiredRole;
import com.testingSecurity.beCareful.roleapplication.RoleApplicationService;
import com.testingSecurity.beCareful.roleapplication.RoleApplicationStatus;
import com.testingSecurity.beCareful.roleapplication.request.ApproveRoleApplicationRequest;
import com.testingSecurity.beCareful.roleapplication.request.CreateRoleApplicationRequest;
import com.testingSecurity.beCareful.roleapplication.request.RejectRoleApplicationRequest;
import com.testingSecurity.beCareful.roleapplication.response.RoleApplicationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/library/applications")
@RequiredArgsConstructor
public class RoleApplicationController {

    private final RoleApplicationService service;

    @PreAuthorize("hasRole('USER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> create(@Valid @ModelAttribute CreateRoleApplicationRequest request,
                                                      @RequestParam("cv") MultipartFile cvFile) {
        RoleApplicationResponse response = service.create(request, cvFile);
        return ResponseEntity.ok(Map.of(
                "message", "Your application has been sent. Admin will review it soon.",
                "data", response
        ));
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping
    public List<RoleApplicationResponse> list(
            @RequestParam(required = false) RoleApplicationStatus status,
            @RequestParam(required = false) RoleApplicationDesiredRole desiredRole,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        return service.list(status, desiredRole, fromDate, toDate);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}/under-review")
    public RoleApplicationResponse underReview(@PathVariable String id) {
        return service.markUnderReview(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}/approve")
    public RoleApplicationResponse approve(@PathVariable String id,
                                           @Valid @RequestBody ApproveRoleApplicationRequest request) {
        return service.approve(id, request.getLoginEmail(), request.getTemporaryPassword());
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @PutMapping("/{id}/reject")
    public RoleApplicationResponse reject(@PathVariable String id,
                                          @Valid @RequestBody RejectRoleApplicationRequest request) {
        return service.reject(id, request.getRejectionReason());
    }

    @PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
    @GetMapping("/{id}/cv")
    public ResponseEntity<Resource> downloadCv(@PathVariable String id) {
        Resource resource = service.loadCv(id);
        String fileName = resource.getFilename() == null ? "cv-file" : resource.getFilename();
        MediaType mediaType = MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + fileName + "\"")
                .body(resource);
    }

    @PreAuthorize("hasRole('USER')")
    @GetMapping("/me/latest")
    public RoleApplicationResponse myLatest() {
        return service.myLatest();
    }
}
