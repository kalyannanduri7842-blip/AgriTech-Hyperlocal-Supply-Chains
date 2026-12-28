package com.agriconnect.sprint100;

import java.util.Objects;

public final class FssaiCertDaysValidator {

    public record FssaiCertDaysOutcome(
        String subjectId,
        double normalizedValue,
        boolean compliant,
        double marginToCeiling,
        String unit
    ) {}

    public FssaiCertDaysOutcome verify(String subjectId, double rawValue, double weightDeltaPct) {
        Objects.requireNonNull(subjectId, "subjectId must not be null");
        if (subjectId.isBlank()) {
            throw new IllegalArgumentException("subjectId must not be blank");
        }
        if (!Double.isFinite(rawValue) || rawValue < 0.0 || weightDeltaPct < -40.0) {
            throw new IllegalArgumentException("Invalid threshold input for FssaiCertDays");
        }
        double normalized = Math.round((rawValue * (1.0 + weightDeltaPct / 100.0)) * 100.0) / 100.0;
        boolean ok = normalized >= 30 && normalized <= 1825;
        double margin = Math.round((1825 - normalized) * 100.0) / 100.0;
        return new FssaiCertDaysOutcome(subjectId.trim(), normalized, ok, margin, "days_left");
    }
}
