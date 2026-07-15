package com.jobtrack.jobtrack.service;

import com.jobtrack.jobtrack.dto.AnalyticsResponse;
import com.jobtrack.jobtrack.dto.ApplicationRequest;
import com.jobtrack.jobtrack.dto.ApplicationResponse;
import com.jobtrack.jobtrack.entity.ApplicationStatus;
import com.jobtrack.jobtrack.entity.JobApplication;
import com.jobtrack.jobtrack.exception.InvalidStatusTransitionException;
import com.jobtrack.jobtrack.exception.ResourceNotFoundException;
import com.jobtrack.jobtrack.repository.JobApplicationRepository;
import com.jobtrack.jobtrack.util.StatusTransitionValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class JobApplicationService {

    private final JobApplicationRepository repository;

    private static final EnumSet<ApplicationStatus> TERMINAL_STATUSES =
            EnumSet.of(ApplicationStatus.OFFER, ApplicationStatus.REJECTED, ApplicationStatus.WITHDRAWN);

    public ApplicationResponse createApplication(ApplicationRequest request) {
        JobApplication application = new JobApplication();
        application.setCompanyName(request.getCompanyName());
        application.setRole(request.getRole());
        application.setAppliedDate(request.getAppliedDate());
        application.setNotes(request.getNotes());
        application.setJobLink(request.getJobLink());
        application.setStatus(ApplicationStatus.APPLIED);
        application.setLastUpdated(LocalDate.now());
        application.setFlaggedStale(false);

        JobApplication saved = repository.save(application);
        return mapToResponse(saved);
    }

    public List<ApplicationResponse> getAllApplications() {
        return repository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ApplicationResponse getApplicationById(String id) {
        return mapToResponse(findByIdOrThrow(id));
    }

    public ApplicationResponse updateDetails(String id, ApplicationRequest request) {
        JobApplication application = findByIdOrThrow(id);
        application.setCompanyName(request.getCompanyName());
        application.setRole(request.getRole());
        application.setAppliedDate(request.getAppliedDate());
        application.setNotes(request.getNotes());
        application.setJobLink(request.getJobLink());
        // Note: status is intentionally not touched here - use updateStatus() for that,
        // since status changes go through transition validation.

        JobApplication updated = repository.save(application);
        return mapToResponse(updated);
    }

    /**
     * Moves an application to a new status, but only if the transition is
     * allowed by the pipeline rules (see StatusTransitionValidator). Any
     * status update also clears the "stale" flag and refreshes lastUpdated,
     * since a status change is itself evidence the application is active.
     */
    public ApplicationResponse updateStatus(String id, ApplicationStatus newStatus) {
        JobApplication application = findByIdOrThrow(id);
        ApplicationStatus currentStatus = application.getStatus();

        if (!StatusTransitionValidator.isValidTransition(currentStatus, newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot move from " + currentStatus + " to " + newStatus +
                            ". Allowed next statuses: " + StatusTransitionValidator.allowedNextStatuses(currentStatus));
        }

        application.setStatus(newStatus);
        application.setLastUpdated(LocalDate.now());
        application.setFlaggedStale(false);

        JobApplication updated = repository.save(application);
        return mapToResponse(updated);
    }

    public void deleteApplication(String id) {
        JobApplication application = findByIdOrThrow(id);
        repository.delete(application);
    }

    public List<ApplicationResponse> getByStatus(ApplicationStatus status) {
        return repository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<ApplicationResponse> getStaleApplications() {
        return repository.findByFlaggedStaleTrue().stream()
                .map(this::mapToResponse)
                .toList();
    }

    public AnalyticsResponse getAnalytics() {
        List<JobApplication> all = repository.findAll();

        long total = all.size();

        Map<String, Long> statusBreakdown = all.stream()
                .collect(Collectors.groupingBy(app -> app.getStatus().name(), Collectors.counting()));

        long offers = statusBreakdown.getOrDefault(ApplicationStatus.OFFER.name(), 0L);
        double successRate = total == 0 ? 0.0 : (offers * 100.0) / total;

        long active = all.stream()
                .filter(app -> !TERMINAL_STATUSES.contains(app.getStatus()))
                .count();

        long stale = all.stream()
                .filter(JobApplication::isFlaggedStale)
                .count();

        return new AnalyticsResponse(total, statusBreakdown, successRate, active, stale);
    }

    // ---- helpers ----

    private JobApplication findByIdOrThrow(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    private ApplicationResponse mapToResponse(JobApplication app) {
        return new ApplicationResponse(
                app.getId(),
                app.getCompanyName(),
                app.getRole(),
                app.getStatus(),
                app.getAppliedDate(),
                app.getLastUpdated(),
                app.getNotes(),
                app.getJobLink(),
                app.isFlaggedStale()
        );
    }
}
