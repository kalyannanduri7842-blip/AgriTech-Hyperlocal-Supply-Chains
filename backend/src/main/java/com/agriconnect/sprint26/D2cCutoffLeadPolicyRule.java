package com.agriconnect.sprint26;

import java.util.Objects;

public final class D2cCutoffLeadPolicyRule {

    public record D2cCutoffLeadVerdict(
        String targetId,
        double adjustedReading,
        boolean withinPolicy,
        double deltaToLimit,
        String unit
    ) {}

    public D2cCutoffLeadVerdict evaluate(String targetId, double measuredReading, double factorPct) {
        Objects.requireNonNull(targetId, "targetId must not be null");
        if (targetId.isBlank()) {
            throw new IllegalArgumentException("targetId must not be blank");
        }
        if (!Double.isFinite(measuredReading) || measuredReading < 0.0 || factorPct < -50.0) {
            throw new IllegalArgumentException("Invalid threshold input for D2cCutoffLead");
        }
        double adjusted = Math.round((measuredReading * (1.0 + factorPct / 100.0)) * 100.0) / 100.0;
        boolean ok = adjusted >= 8 && adjusted <= 48;
        double delta = Math.round((48 - adjusted) * 100.0) / 100.0;
        return new D2cCutoffLeadVerdict(targetId.trim(), adjusted, ok, delta, "hours");
    }
}
