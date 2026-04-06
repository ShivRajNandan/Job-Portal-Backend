package com.jobportal.controller;

import com.jobportal.dto.request.JobRequest;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import com.jobportal.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    // PUBLIC
    @GetMapping("/all")
    public ResponseEntity<Page<Job>> getAllJobs(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(jobService.getAllActiveJobs(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Job> getJobById(@PathVariable Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<Job>> searchJobs(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String company,
            @RequestParam(required = false) JobType jobType,
            @RequestParam(required = false) String experienceLevel,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(
                jobService.searchJobs(title, location, company, jobType, experienceLevel, pageable));
    }

    // RECRUITER ONLY
    @PostMapping("/post")
    public ResponseEntity<Job> postJob(@AuthenticationPrincipal UserDetails userDetails,
                                        @Valid @RequestBody JobRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jobService.postJob(userDetails.getUsername(), request));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Job> updateJob(@AuthenticationPrincipal UserDetails userDetails,
                                          @PathVariable Long id,
                                          @Valid @RequestBody JobRequest request) {
        return ResponseEntity.ok(jobService.updateJob(userDetails.getUsername(), id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteJob(@AuthenticationPrincipal UserDetails userDetails,
                                           @PathVariable Long id) {
        jobService.deleteJob(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/my-jobs")
    public ResponseEntity<Page<Job>> getMyJobs(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(jobService.getJobsByRecruiter(userDetails.getUsername(), pageable));
    }
}
