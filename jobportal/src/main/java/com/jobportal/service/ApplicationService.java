package com.jobportal.service;

import com.jobportal.dto.request.ApplicationRequest;
import com.jobportal.entity.JobApplication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ApplicationService {
    JobApplication apply(String candidateEmail, ApplicationRequest request);
    Page<JobApplication> getMyApplications(String candidateEmail, Pageable pageable);
    JobApplication getApplicationById(String candidateEmail, Long applicationId);
    Page<JobApplication> getApplicationsForJob(String recruiterEmail, Long jobId,
                                                String status, Pageable pageable);
    JobApplication updateApplicationStatus(String actorEmail, Long applicationId, String status);
}
