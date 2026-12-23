package com.agriconnect.sprint25;

import java.util.Objects;

public final class YieldConfidenceBandEvaluator {

    public record YieldConfidenceBandAssessment(
        String referenceId,
        double observedValue,
        boolean compliant,
        double marginFromCeiling,
        String unit
    ) {}

    public YieldConfidenceBandAssessment evaluate(String referenceId, double observedValue, double penaltyFactor) {
        Objects.requireNonNull(referenceId, "referenceId is required");
        if (referenceId.isBlank()) {
            throw new IllegalArgumentException("referenceId must not be blank");
        }
        if (!Double.isFinite(observedValue) || observedValue < 0.0 || penaltyFactor < 0.0) {
            throw new IllegalArgumentException("Invalid numeric input for YieldConfidenceBand");
        }
        double effective = Math.round((observedValue * (1.0 + penaltyFactor)) * 100.0) / 100.0;
        boolean compliant = effective >= 0 && effective <= 15;
        double margin = Math.round((15 - effective) * 100.0) / 100.0;
        return new YieldConfidenceBandAssessment(referenceId.trim(), effective, compliant, margin, "pct_err");
    }
}
