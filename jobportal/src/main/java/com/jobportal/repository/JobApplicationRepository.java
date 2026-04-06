package com.jobportal.repository;

import com.jobportal.entity.ApplicationStatus;
import com.jobportal.entity.Job;
import com.jobportal.entity.JobApplication;
import com.jobportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobApplicationRepository extends JpaRepository<JobApplication, Long> {

    Page<JobApplication> findByCandidate(User candidate, Pageable pageable);

    Page<JobApplication> findByJob(Job job, Pageable pageable);

    Page<JobApplication> findByJobAndStatus(Job job, ApplicationStatus status, Pageable pageable);

    Optional<JobApplication> findByCandidateAndJob(User candidate, Job job);

    boolean existsByCandidateAndJob(User candidate, Job job);
}
