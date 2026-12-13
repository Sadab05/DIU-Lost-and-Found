package com.diu.lostandfound.model;

/**
 * Type-safe Enum representing whether an item post is LOST or FOUND.
 */
public enum PostType {
    LOST("Lost"),
    FOUND("Found");

    private final String displayName;

    PostType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
