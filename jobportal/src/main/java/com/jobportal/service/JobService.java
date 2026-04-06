package com.jobportal.service;

import com.jobportal.dto.request.JobRequest;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface JobService {
    Job postJob(String recruiterEmail, JobRequest request);
    Job updateJob(String recruiterEmail, Long jobId, JobRequest request);
    void deleteJob(String recruiterEmail, Long jobId);
    Job getJobById(Long jobId);
    Page<Job> getAllActiveJobs(Pageable pageable);
    Page<Job> searchJobs(String title, String location, String company,
                         JobType jobType, String experienceLevel, Pageable pageable);
    Page<Job> getJobsByRecruiter(String recruiterEmail, Pageable pageable);
}
