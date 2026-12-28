package com.agriconnect.sprint100;

import java.util.Objects;

public final class ProbeVoltFloorValidator {

    public record ProbeVoltFloorOutcome(
        String subjectId,
        double normalizedValue,
        boolean compliant,
        double marginToCeiling,
        String unit
    ) {}

    public ProbeVoltFloorOutcome verify(String subjectId, double rawValue, double weightDeltaPct) {
        Objects.requireNonNull(subjectId, "subjectId must not be null");
        if (subjectId.isBlank()) {
            throw new IllegalArgumentException("subjectId must not be blank");
        }
        if (!Double.isFinite(rawValue) || rawValue < 0.0 || weightDeltaPct < -40.0) {
            throw new IllegalArgumentException("Invalid threshold input for ProbeVoltFloor");
        }
        double normalized = Math.round((rawValue * (1.0 + weightDeltaPct / 100.0)) * 100.0) / 100.0;
        boolean ok = normalized >= 3.35 && normalized <= 4.2;
        double margin = Math.round((4.2 - normalized) * 100.0) / 100.0;
        return new ProbeVoltFloorOutcome(subjectId.trim(), normalized, ok, margin, "volts");
    }
}
