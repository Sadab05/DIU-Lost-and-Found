package com.diu.lostandfound.model;

/**
 * Type-safe Enum tracking the lifecycle status of a Lost/Found post.
 *
 * OPEN             -> Active post waiting for a claim or found report.
 * PENDING_APPROVAL -> A student submitted a request; waiting for Admin verification.
 * RESOLVED         -> Admin confirmed handover/drop-off; case closed.
 */
public enum PostStatus {
    OPEN("Open"),
    PENDING_APPROVAL("Pending Approval"),
    RESOLVED("Resolved");

    private final String displayName;

    PostStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
