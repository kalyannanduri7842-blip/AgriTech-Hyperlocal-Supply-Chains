package com.agriconnect.sprint25;

import java.util.Objects;

public final class ShrinkageToleranceEvaluator {

    public record ShrinkageToleranceAssessment(
        String referenceId,
        double observedValue,
        boolean compliant,
        double marginFromCeiling,
        String unit
    ) {}

    public ShrinkageToleranceAssessment evaluate(String referenceId, double observedValue, double penaltyFactor) {
        Objects.requireNonNull(referenceId, "referenceId is required");
        if (referenceId.isBlank()) {
            throw new IllegalArgumentException("referenceId must not be blank");
        }
        if (!Double.isFinite(observedValue) || observedValue < 0.0 || penaltyFactor < 0.0) {
            throw new IllegalArgumentException("Invalid numeric input for ShrinkageTolerance");
        }
        double effective = Math.round((observedValue * (1.0 + penaltyFactor)) * 100.0) / 100.0;
        boolean compliant = effective >= 0 && effective <= 4.5;
        double margin = Math.round((4.5 - effective) * 100.0) / 100.0;
        return new ShrinkageToleranceAssessment(referenceId.trim(), effective, compliant, margin, "pct");
    }
}
