package com.jobportal.controller;

import com.jobportal.dto.request.ApplicationRequest;
import com.jobportal.entity.JobApplication;
import com.jobportal.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    // CANDIDATE
    @PostMapping("/apply")
    @PreAuthorize("hasAuthority('ROLE_CANDIDATE')")
    public ResponseEntity<JobApplication> apply(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(userDetails.getUsername(), request));
    }

    @GetMapping("/my-applications")
    @PreAuthorize("hasAuthority('ROLE_CANDIDATE')")
    public ResponseEntity<Page<JobApplication>> getMyApplications(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 10, sort = "appliedAt") Pageable pageable) {
        return ResponseEntity.ok(
                applicationService.getMyApplications(userDetails.getUsername(), pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_CANDIDATE')")
    public ResponseEntity<JobApplication> getApplicationById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        return ResponseEntity.ok(
                applicationService.getApplicationById(userDetails.getUsername(), id));
    }

    // RECRUITER - view applications for their job
    @GetMapping("/job/{jobId}")
    @PreAuthorize("hasAuthority('ROLE_RECRUITER')")
    public ResponseEntity<Page<JobApplication>> getApplicationsForJob(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long jobId,
            @RequestParam(required = false) String status,
            @PageableDefault(size = 10, sort = "appliedAt") Pageable pageable) {
        return ResponseEntity.ok(
                applicationService.getApplicationsForJob(
                        userDetails.getUsername(), jobId, status, pageable));
    }

    // RECRUITER or ADMIN - update application status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_RECRUITER', 'ROLE_ADMIN')")
    public ResponseEntity<JobApplication> updateStatus(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(
                applicationService.updateApplicationStatus(userDetails.getUsername(), id, status));
    }
}
