package com.jobtrack.jobtrack.repository;

import com.jobtrack.jobtrack.entity.ApplicationStatus;
import com.jobtrack.jobtrack.entity.JobApplication;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDate;
import java.util.List;

public interface JobApplicationRepository extends MongoRepository<JobApplication, String> {

    List<JobApplication> findByStatus(ApplicationStatus status);

    List<JobApplication> findByFlaggedStaleTrue();

    // Used by the scheduler to find applications that haven't been touched recently
    // and are still in an "active" (non-terminal) status.
    List<JobApplication> findByLastUpdatedBeforeAndStatusNotInAndFlaggedStaleFalse(
            LocalDate cutoffDate, List<ApplicationStatus> terminalStatuses);
}
