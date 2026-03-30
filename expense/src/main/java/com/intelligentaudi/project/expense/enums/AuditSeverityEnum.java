package com.intelligentaudi.project.expense.enums;

public enum AuditSeverityEnum {
    BLOCK,
    WARN;

    public static AuditSeverityEnum from(String raw) {
        if (raw == null) {
            return WARN;
        }
        for (AuditSeverityEnum value : values()) {
            if (value.name().equalsIgnoreCase(raw.trim())) {
                return value;
            }
        }
        return WARN;
    }
}
