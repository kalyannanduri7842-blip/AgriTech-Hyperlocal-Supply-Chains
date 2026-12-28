package com.agriconnect.sprint100;

import java.util.Objects;

public final class FpoPatronagePctValidator {

    public record FpoPatronagePctOutcome(
        String subjectId,
        double normalizedValue,
        boolean compliant,
        double marginToCeiling,
        String unit
    ) {}

    public FpoPatronagePctOutcome verify(String subjectId, double rawValue, double weightDeltaPct) {
        Objects.requireNonNull(subjectId, "subjectId must not be null");
        if (subjectId.isBlank()) {
            throw new IllegalArgumentException("subjectId must not be blank");
        }
        if (!Double.isFinite(rawValue) || rawValue < 0.0 || weightDeltaPct < -40.0) {
            throw new IllegalArgumentException("Invalid threshold input for FpoPatronagePct");
        }
        double normalized = Math.round((rawValue * (1.0 + weightDeltaPct / 100.0)) * 100.0) / 100.0;
        boolean ok = normalized >= 80 && normalized <= 98;
        double margin = Math.round((98 - normalized) * 100.0) / 100.0;
        return new FpoPatronagePctOutcome(subjectId.trim(), normalized, ok, margin, "pct");
    }
}
