package com.diu.lostandfound.model;

/**
 * Type-safe Enum distinguishing the two Helpdesk workflows:
 *
 * CLAIM        -> Student claims ownership of a FOUND item.
 * FOUND_REPORT -> Student reports finding a LOST item and drops it at the Helpdesk.
 */
public enum RequestType {
    CLAIM("Ownership Claim"),
    FOUND_REPORT("Found Item Report");

    private final String displayName;

    RequestType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
