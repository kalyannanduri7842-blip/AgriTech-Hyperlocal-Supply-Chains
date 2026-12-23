package com.agriconnect.sprint25;

import java.util.Objects;

public final class KisanAcreageBoundEvaluator {

    public record KisanAcreageBoundAssessment(
        String referenceId,
        double observedValue,
        boolean compliant,
        double marginFromCeiling,
        String unit
    ) {}

    public KisanAcreageBoundAssessment evaluate(String referenceId, double observedValue, double penaltyFactor) {
        Objects.requireNonNull(referenceId, "referenceId is required");
        if (referenceId.isBlank()) {
            throw new IllegalArgumentException("referenceId must not be blank");
        }
        if (!Double.isFinite(observedValue) || observedValue < 0.0 || penaltyFactor < 0.0) {
            throw new IllegalArgumentException("Invalid numeric input for KisanAcreageBound");
        }
        double effective = Math.round((observedValue * (1.0 + penaltyFactor)) * 100.0) / 100.0;
        boolean compliant = effective >= 0.5 && effective <= 250;
        double margin = Math.round((250 - effective) * 100.0) / 100.0;
        return new KisanAcreageBoundAssessment(referenceId.trim(), effective, compliant, margin, "acres");
    }
}
