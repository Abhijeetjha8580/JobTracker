package com.jobtrack.jobtrack.util;

import com.jobtrack.jobtrack.entity.ApplicationStatus;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.jobtrack.jobtrack.entity.ApplicationStatus.*;

/**
 * Encodes the rules for which application-status transitions are allowed.
 * This is the core "business logic" of JobTrack: a status can only move
 * forward through a sensible pipeline, never backward, and terminal
 * statuses (REJECTED, WITHDRAWN) cannot transition anywhere else.
 */
public class StatusTransitionValidator {

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ALLOWED_TRANSITIONS = new EnumMap<>(ApplicationStatus.class);

    static {
        ALLOWED_TRANSITIONS.put(APPLIED, EnumSet.of(OA, INTERVIEW, REJECTED, WITHDRAWN));
        ALLOWED_TRANSITIONS.put(OA, EnumSet.of(INTERVIEW, REJECTED, WITHDRAWN));
        // INTERVIEW can loop to itself to represent multiple interview rounds
        ALLOWED_TRANSITIONS.put(INTERVIEW, EnumSet.of(INTERVIEW, OFFER, REJECTED, WITHDRAWN));
        ALLOWED_TRANSITIONS.put(OFFER, EnumSet.of(WITHDRAWN));
        ALLOWED_TRANSITIONS.put(REJECTED, EnumSet.noneOf(ApplicationStatus.class));
        ALLOWED_TRANSITIONS.put(WITHDRAWN, EnumSet.noneOf(ApplicationStatus.class));
    }

    private StatusTransitionValidator() {
        // utility class, no instances
    }

    public static boolean isValidTransition(ApplicationStatus from, ApplicationStatus to) {
        if (from == to) {
            // Only INTERVIEW is allowed to "transition" to itself (extra rounds).
            // Every other status re-applying the same status is a no-op, not an error,
            // but we don't want REJECTED -> REJECTED etc. treated as meaningful movement.
            return from == INTERVIEW;
        }
        return ALLOWED_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(ApplicationStatus.class)).contains(to);
    }

    public static Set<ApplicationStatus> allowedNextStatuses(ApplicationStatus from) {
        return ALLOWED_TRANSITIONS.getOrDefault(from, EnumSet.noneOf(ApplicationStatus.class));
    }
}
