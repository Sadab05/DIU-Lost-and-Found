package com.diu.lostandfound.model;

/**
 * Type-safe Enum tracking Admin verification state for a HelpdeskRequest.
 */
public enum RequestStatus {
    PENDING("Pending"),
    APPROVED("Approved"),
    REJECTED("Rejected");

    private final String displayName;

    RequestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
