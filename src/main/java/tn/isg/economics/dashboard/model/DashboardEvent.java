package tn.isg.economics.dashboard.model;

import java.time.LocalDateTime;

/** Immutable event record for Observer/EventBus. */
public record DashboardEvent(
        DashboardEventType type,
        String message,
        LocalDateTime at
) {
    public static DashboardEvent of(DashboardEventType type, String message) {
        return new DashboardEvent(type, message, LocalDateTime.now());
    }
}
