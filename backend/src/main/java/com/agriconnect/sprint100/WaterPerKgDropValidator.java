package com.agriconnect.sprint100;

import java.util.Objects;

public final class WaterPerKgDropValidator {

    public record WaterPerKgDropOutcome(
        String subjectId,
        double normalizedValue,
        boolean compliant,
        double marginToCeiling,
        String unit
    ) {}

    public WaterPerKgDropOutcome verify(String subjectId, double rawValue, double weightDeltaPct) {
        Objects.requireNonNull(subjectId, "subjectId must not be null");
        if (subjectId.isBlank()) {
            throw new IllegalArgumentException("subjectId must not be blank");
        }
        if (!Double.isFinite(rawValue) || rawValue < 0.0 || weightDeltaPct < -40.0) {
            throw new IllegalArgumentException("Invalid threshold input for WaterPerKgDrop");
        }
        double normalized = Math.round((rawValue * (1.0 + weightDeltaPct / 100.0)) * 100.0) / 100.0;
        boolean ok = normalized >= 40 && normalized <= 450;
        double margin = Math.round((450 - normalized) * 100.0) / 100.0;
        return new WaterPerKgDropOutcome(subjectId.trim(), normalized, ok, margin, "l_per_kg");
    }
}
