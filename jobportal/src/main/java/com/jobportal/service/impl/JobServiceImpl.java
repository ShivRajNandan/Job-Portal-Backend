package com.jobportal.service.impl;

import com.jobportal.dto.request.JobRequest;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import com.jobportal.entity.User;
import com.jobportal.exception.ResourceNotFoundException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.JobService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JobServiceImpl implements JobService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    @Override
    public Job postJob(String recruiterEmail, JobRequest request) {
        User recruiter = getUser(recruiterEmail);

        Job job = Job.builder()
                .title(request.getTitle())
                .company(request.getCompany())
                .location(request.getLocation())
                .description(request.getDescription())
                .requirements(request.getRequirements())
                .jobType(request.getJobType())
                .minSalary(request.getMinSalary())
                .maxSalary(request.getMaxSalary())
                .experienceLevel(request.getExperienceLevel())
                .active(true)
                .postedBy(recruiter)
                .build();

        return jobRepository.save(job);
    }

    @Override
    public Job updateJob(String recruiterEmail, Long jobId, JobRequest request) {
        User recruiter = getUser(recruiterEmail);
        Job job = getJobById(jobId);

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new UnauthorizedException("You are not authorized to update this job");
        }

        job.setTitle(request.getTitle());
        job.setCompany(request.getCompany());
        job.setLocation(request.getLocation());
        job.setDescription(request.getDescription());
        job.setRequirements(request.getRequirements());
        job.setJobType(request.getJobType());
        job.setMinSalary(request.getMinSalary());
        job.setMaxSalary(request.getMaxSalary());
        job.setExperienceLevel(request.getExperienceLevel());

        return jobRepository.save(job);
    }

    @Override
    public void deleteJob(String recruiterEmail, Long jobId) {
        User recruiter = getUser(recruiterEmail);
        Job job = getJobById(jobId);

        if (!job.getPostedBy().getId().equals(recruiter.getId())) {
            throw new UnauthorizedException("You are not authorized to delete this job");
        }

        job.setActive(false);
        jobRepository.save(job);
    }

    @Override
    public Job getJobById(Long jobId) {
        return jobRepository.findById(jobId)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + jobId));
    }

    @Override
    public Page<Job> getAllActiveJobs(Pageable pageable) {
        return jobRepository.findByActiveTrue(pageable);
    }

    @Override
    public Page<Job> searchJobs(String title, String location, String company,
                                 JobType jobType, String experienceLevel, Pageable pageable) {
        return jobRepository.searchJobs(title, location, company, jobType, experienceLevel, pageable);
    }

    @Override
    public Page<Job> getJobsByRecruiter(String recruiterEmail, Pageable pageable) {
        User recruiter = getUser(recruiterEmail);
        return jobRepository.findByPostedBy(recruiter, pageable);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
