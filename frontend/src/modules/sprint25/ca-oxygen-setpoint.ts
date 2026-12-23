export interface CaOxygenSetpointInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface CaOxygenSetpointResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'pct_o2';
}

/**
 * Keeps controlled-atmosphere oxygen safely in 1.5%-3.0%.
 */
export function evaluateCaOxygenSetpoint(input: CaOxygenSetpointInput): CaOxygenSetpointResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite ca_oxygen_setpoint_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 1.5 && effectiveValue <= 3.0;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((3.0 - effectiveValue).toFixed(2)),
    unit: 'pct_o2',
  };
}
