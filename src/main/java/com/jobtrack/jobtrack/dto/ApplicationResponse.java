package com.jobtrack.jobtrack.dto;

import com.jobtrack.jobtrack.entity.ApplicationStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationResponse {

    private String id;
    private String companyName;
    private String role;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private LocalDate lastUpdated;
    private String notes;
    private String jobLink;
    private boolean flaggedStale;
}
