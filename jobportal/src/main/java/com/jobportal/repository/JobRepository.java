package com.jobportal.repository;

import com.jobportal.entity.Job;
import com.jobportal.entity.JobType;
import com.jobportal.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface JobRepository extends JpaRepository<Job, Long> {

    // Search with filters and pagination - demonstrates query tuning
    @Query("SELECT j FROM Job j WHERE j.active = true " +
           "AND (:title IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
           "AND (:location IS NULL OR LOWER(j.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:company IS NULL OR LOWER(j.company) LIKE LOWER(CONCAT('%', :company, '%'))) " +
           "AND (:jobType IS NULL OR j.jobType = :jobType) " +
           "AND (:experienceLevel IS NULL OR LOWER(j.experienceLevel) = LOWER(:experienceLevel))")
    Page<Job> searchJobs(@Param("title") String title,
                         @Param("location") String location,
                         @Param("company") String company,
                         @Param("jobType") JobType jobType,
                         @Param("experienceLevel") String experienceLevel,
                         Pageable pageable);

    Page<Job> findByActiveTrue(Pageable pageable);

    Page<Job> findByPostedBy(User recruiter, Pageable pageable);
}
