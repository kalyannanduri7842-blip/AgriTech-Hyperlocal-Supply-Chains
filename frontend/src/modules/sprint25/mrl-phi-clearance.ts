export interface MrlPhiClearanceInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface MrlPhiClearanceResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'days';
}

/**
 * Blocks harvest booking before mandatory pesticide PHI days.
 */
export function evaluateMrlPhiClearance(input: MrlPhiClearanceInput): MrlPhiClearanceResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite mrl_phi_clearance_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 14 && effectiveValue <= 90;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((90 - effectiveValue).toFixed(2)),
    unit: 'days',
  };
}
