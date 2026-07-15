package com.jobtrack.jobtrack.dto;

import com.jobtrack.jobtrack.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StatusUpdateRequest {

    @NotNull(message = "New status is required")
    private ApplicationStatus newStatus;
}
