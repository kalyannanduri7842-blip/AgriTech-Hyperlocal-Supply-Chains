package com.agriconnect.sprint25;

import java.util.Objects;

public final class EveningMarkdownCapEvaluator {

    public record EveningMarkdownCapAssessment(
        String referenceId,
        double observedValue,
        boolean compliant,
        double marginFromCeiling,
        String unit
    ) {}

    public EveningMarkdownCapAssessment evaluate(String referenceId, double observedValue, double penaltyFactor) {
        Objects.requireNonNull(referenceId, "referenceId is required");
        if (referenceId.isBlank()) {
            throw new IllegalArgumentException("referenceId must not be blank");
        }
        if (!Double.isFinite(observedValue) || observedValue < 0.0 || penaltyFactor < 0.0) {
            throw new IllegalArgumentException("Invalid numeric input for EveningMarkdownCap");
        }
        double effective = Math.round((observedValue * (1.0 + penaltyFactor)) * 100.0) / 100.0;
        boolean compliant = effective >= 5 && effective <= 45;
        double margin = Math.round((45 - effective) * 100.0) / 100.0;
        return new EveningMarkdownCapAssessment(referenceId.trim(), effective, compliant, margin, "pct_off");
    }
}
