package com.jobtrack.jobtrack.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobApplication {

    @Id
    private String id;

    private String companyName;
    private String role;
    private ApplicationStatus status;
    private LocalDate appliedDate;
    private LocalDate lastUpdated;
    private String notes;
    private String jobLink;
    private boolean flaggedStale = false;   // set by the scheduler when an application has gone quiet too long
}
