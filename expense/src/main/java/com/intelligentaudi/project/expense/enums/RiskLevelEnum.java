package com.intelligentaudi.project.expense.enums;

public enum RiskLevelEnum {
    LOW,
    MEDIUM,
    HIGH;

    public static RiskLevelEnum fromScore(int score) {
        if (score >= 70) {
            return HIGH;
        }
        if (score >= 40) {
            return MEDIUM;
        }
        return LOW;
    }
}
