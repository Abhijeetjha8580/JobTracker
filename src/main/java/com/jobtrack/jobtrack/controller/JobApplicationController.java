package com.jobtrack.jobtrack.controller;

import com.jobtrack.jobtrack.dto.AnalyticsResponse;
import com.jobtrack.jobtrack.dto.ApplicationRequest;
import com.jobtrack.jobtrack.dto.ApplicationResponse;
import com.jobtrack.jobtrack.dto.StatusUpdateRequest;
import com.jobtrack.jobtrack.entity.ApplicationStatus;
import com.jobtrack.jobtrack.service.JobApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
@Tag(name = "Applications", description = "Track job applications through their pipeline, from applied to offer")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    @Operation(summary = "Log a new job application", description = "New applications always start in APPLIED status.")
    @PostMapping
    public ResponseEntity<ApplicationResponse> create(@Valid @RequestBody ApplicationRequest request) {
        ApplicationResponse response = applicationService.createApplication(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "List all applications")
    @GetMapping
    public ResponseEntity<List<ApplicationResponse>> getAll() {
        return ResponseEntity.ok(applicationService.getAllApplications());
    }

    @Operation(summary = "Get a single application by its ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApplicationResponse> getById(@PathVariable String id) {
        return ResponseEntity.ok(applicationService.getApplicationById(id));
    }

    @Operation(summary = "Update application details",
            description = "Updates company/role/notes/link. Does not change status - use the /status endpoint for that.")
    @PutMapping("/{id}")
    public ResponseEntity<ApplicationResponse> updateDetails(
            @PathVariable String id, @Valid @RequestBody ApplicationRequest request) {
        return ResponseEntity.ok(applicationService.updateDetails(id, request));
    }

    @Operation(summary = "Move an application to a new status",
            description = "Only valid pipeline transitions are allowed (e.g. APPLIED -> INTERVIEW is fine, "
                    + "REJECTED -> INTERVIEW is not). Returns 409 Conflict for an invalid transition.")
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable String id, @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(applicationService.updateStatus(id, request.getNewStatus()));
    }

    @Operation(summary = "Delete an application")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        applicationService.deleteApplication(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Filter applications by status")
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ApplicationResponse>> getByStatus(
            @Parameter(description = "One of: APPLIED, OA, INTERVIEW, OFFER, REJECTED, WITHDRAWN")
            @PathVariable ApplicationStatus status) {
        return ResponseEntity.ok(applicationService.getByStatus(status));
    }

    @Operation(summary = "List applications flagged as needing follow-up",
            description = "Populated by the daily staleness-check job for applications with no update in a while.")
    @GetMapping("/stale")
    public ResponseEntity<List<ApplicationResponse>> getStale() {
        return ResponseEntity.ok(applicationService.getStaleApplications());
    }

    @Operation(summary = "Get application pipeline analytics",
            description = "Total applications, breakdown by status, success rate, and active/stale counts.")
    @GetMapping("/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics() {
        return ResponseEntity.ok(applicationService.getAnalytics());
    }
}
