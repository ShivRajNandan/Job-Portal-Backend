package com.jobportal.dto.request;

import com.jobportal.entity.JobType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class JobRequest {

    @NotBlank(message = "Title is required")
    private String title;

    @NotBlank(message = "Company is required")
    private String company;

    @NotBlank(message = "Location is required")
    private String location;

    private String description;

    private String requirements;

    @NotNull(message = "Job type is required")
    private JobType jobType;

    private BigDecimal minSalary;
    private BigDecimal maxSalary;

    private String experienceLevel;
}
