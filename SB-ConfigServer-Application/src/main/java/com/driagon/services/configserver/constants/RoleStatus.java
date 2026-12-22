package com.driagon.services.configserver.constants;

public enum RoleStatus {

    ENABLED(1),
    DISABLED(0);

    private final int value;

    RoleStatus(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static RoleStatus fromValue(int value) {
        for (RoleStatus status : RoleStatus.values()) {
            if (status.getValue() == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown RoleStatus value: " + value);
    }
}