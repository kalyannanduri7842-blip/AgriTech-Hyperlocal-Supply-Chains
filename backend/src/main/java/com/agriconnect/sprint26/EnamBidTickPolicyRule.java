package com.agriconnect.sprint26;

import java.util.Objects;

public final class EnamBidTickPolicyRule {

    public record EnamBidTickVerdict(
        String targetId,
        double adjustedReading,
        boolean withinPolicy,
        double deltaToLimit,
        String unit
    ) {}

    public EnamBidTickVerdict evaluate(String targetId, double measuredReading, double factorPct) {
        Objects.requireNonNull(targetId, "targetId must not be null");
        if (targetId.isBlank()) {
            throw new IllegalArgumentException("targetId must not be blank");
        }
        if (!Double.isFinite(measuredReading) || measuredReading < 0.0 || factorPct < -50.0) {
            throw new IllegalArgumentException("Invalid threshold input for EnamBidTick");
        }
        double adjusted = Math.round((measuredReading * (1.0 + factorPct / 100.0)) * 100.0) / 100.0;
        boolean ok = adjusted >= 5 && adjusted <= 100;
        double delta = Math.round((100 - adjusted) * 100.0) / 100.0;
        return new EnamBidTickVerdict(targetId.trim(), adjusted, ok, delta, "inr_tick");
    }
}
