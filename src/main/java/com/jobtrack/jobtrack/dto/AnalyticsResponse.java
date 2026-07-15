package com.jobtrack.jobtrack.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnalyticsResponse {

    private long totalApplications;
    private Map<String, Long> statusBreakdown;
    private double successRatePercent;   // offers / total, as a percentage
    private long activeApplications;     // not yet in a terminal state (offer/rejected/withdrawn)
    private long staleApplications;      // flagged as needing follow-up
}
