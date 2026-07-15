package com.jobtrack.jobtrack.scheduler;

import com.jobtrack.jobtrack.entity.ApplicationStatus;
import com.jobtrack.jobtrack.entity.JobApplication;
import com.jobtrack.jobtrack.repository.JobApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StalenessScheduler {

    private static final Logger log = LoggerFactory.getLogger(StalenessScheduler.class);

    private final JobApplicationRepository repository;

    // How many days of silence before an active application is flagged as needing follow-up.
    @Value("${jobtrack.staleness.days-threshold:14}")
    private int staleDaysThreshold;

    private static final List<ApplicationStatus> TERMINAL_STATUSES =
            List.of(ApplicationStatus.OFFER, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN);

    /**
     * Runs daily at 8:00 AM. Any application still in an active (non-terminal)
     * status that hasn't been updated in staleDaysThreshold days gets flagged,
     * surfacing it via GET /api/applications/stale as needing a follow-up.
     */
    @Scheduled(cron = "0 0 8 * * *")
    public void flagStaleApplications() {
        LocalDate cutoffDate = LocalDate.now().minusDays(staleDaysThreshold);

        List<JobApplication> staleCandidates = repository
                .findByLastUpdatedBeforeAndStatusNotInAndFlaggedStaleFalse(cutoffDate, TERMINAL_STATUSES);

        for (JobApplication application : staleCandidates) {
            application.setFlaggedStale(true);
            repository.save(application);
            log.info("FOLLOW-UP NEEDED: '{}' ({}) - no update since {}, currently {}",
                    application.getCompanyName(), application.getRole(),
                    application.getLastUpdated(), application.getStatus());
        }

        log.info("Staleness check finished. {} application(s) flagged as needing follow-up.", staleCandidates.size());
    }
}
