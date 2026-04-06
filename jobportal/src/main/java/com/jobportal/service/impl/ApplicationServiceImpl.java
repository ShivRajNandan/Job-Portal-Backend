package com.jobportal.service.impl;

import com.jobportal.dto.request.ApplicationRequest;
import com.jobportal.entity.*;
import com.jobportal.exception.BadRequestException;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.repository.JobApplicationRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.ApplicationService;
import com.jobportal.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ApplicationServiceImpl implements ApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final JobService jobService;

    @Override
    @Transactional
    public JobApplication apply(String candidateEmail, ApplicationRequest request) {
        User candidate = getUser(candidateEmail);
        Job job = jobService.getJobById(request.getJobId());

        if (!job.isActive()) {
            throw new BadRequestException("This job posting is no longer active");
        }

        if (applicationRepository.existsByCandidateAndJob(candidate, job)) {
            throw new BadRequestException("You have already applied to this job");
        }

        JobApplication application = JobApplication.builder()
                .job(job)
                .candidate(candidate)
                .coverLetter(request.getCoverLetter())
                .resumeLink(request.getResumeLink())
                .status(ApplicationStatus.APPLIED)
                .build();

        return applicationRepository.save(application);
    }

    @Override
    public Page<JobApplication> getMyApplications(String candidateEmail, Pageable pageable) {
        User candidate = getUser(candidateEmail);
        return applicationRepository.findByCandidate(candidate, pageable);
    }

    @Override
    public JobApplication getApplicationById(String candidateEmail, Long applicationId) {
        User candidate = getUser(candidateEmail);
        JobApplication application = getApplication(applicationId);

        if (!application.getCandidate().getId().equals(candidate.getId())) {
            throw new UnauthorizedException("Access denied to this application");
        }

        return application;
    }

    @Override
    public Page<JobApplication> getApplicationsForJob(String recruiterEmail, Long jobId,
                                                       String status, Pageable pageable) {
        User recruiter = getUser(recruiterEmail);
        Job job = jobService.getJobById(jobId);

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new UnauthorizedException("You are not authorized to view applications for this job");
        }

        if (status != null) {
            try {
                ApplicationStatus appStatus = ApplicationStatus.valueOf(status.toUpperCase());
                return applicationRepository.findByJobAndStatus(job, appStatus, pageable);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid status: " + status);
            }
        }

        return applicationRepository.findByJob(job, pageable);
    }

    @Override
    @Transactional
    public JobApplication updateApplicationStatus(String actorEmail, Long applicationId, String status) {
        JobApplication application = getApplication(applicationId);

        try {
            application.setStatus(ApplicationStatus.valueOf(status.toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid application status: " + status);
        }

        return applicationRepository.save(application);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private JobApplication getApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }
}
