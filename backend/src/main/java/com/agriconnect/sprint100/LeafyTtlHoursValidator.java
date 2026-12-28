package com.agriconnect.sprint100;

import java.util.Objects;

public final class LeafyTtlHoursValidator {

    public record LeafyTtlHoursOutcome(
        String subjectId,
        double normalizedValue,
        boolean compliant,
        double marginToCeiling,
        String unit
    ) {}

    public LeafyTtlHoursOutcome verify(String subjectId, double rawValue, double weightDeltaPct) {
        Objects.requireNonNull(subjectId, "subjectId must not be null");
        if (subjectId.isBlank()) {
            throw new IllegalArgumentException("subjectId must not be blank");
        }
        if (!Double.isFinite(rawValue) || rawValue < 0.0 || weightDeltaPct < -40.0) {
            throw new IllegalArgumentException("Invalid threshold input for LeafyTtlHours");
        }
        double normalized = Math.round((rawValue * (1.0 + weightDeltaPct / 100.0)) * 100.0) / 100.0;
        boolean ok = normalized >= 1 && normalized <= 14;
        double margin = Math.round((14 - normalized) * 100.0) / 100.0;
        return new LeafyTtlHoursOutcome(subjectId.trim(), normalized, ok, margin, "hours");
    }
}
