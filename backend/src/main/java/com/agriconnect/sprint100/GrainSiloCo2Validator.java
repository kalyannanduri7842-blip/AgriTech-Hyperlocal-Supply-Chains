package com.agriconnect.sprint100;

import java.util.Objects;

public final class GrainSiloCo2Validator {

    public record GrainSiloCo2Outcome(
        String subjectId,
        double normalizedValue,
        boolean compliant,
        double marginToCeiling,
        String unit
    ) {}

    public GrainSiloCo2Outcome verify(String subjectId, double rawValue, double weightDeltaPct) {
        Objects.requireNonNull(subjectId, "subjectId must not be null");
        if (subjectId.isBlank()) {
            throw new IllegalArgumentException("subjectId must not be blank");
        }
        if (!Double.isFinite(rawValue) || rawValue < 0.0 || weightDeltaPct < -40.0) {
            throw new IllegalArgumentException("Invalid threshold input for GrainSiloCo2");
        }
        double normalized = Math.round((rawValue * (1.0 + weightDeltaPct / 100.0)) * 100.0) / 100.0;
        boolean ok = normalized >= 350 && normalized <= 900;
        double margin = Math.round((900 - normalized) * 100.0) / 100.0;
        return new GrainSiloCo2Outcome(subjectId.trim(), normalized, ok, margin, "ppm");
    }
}
