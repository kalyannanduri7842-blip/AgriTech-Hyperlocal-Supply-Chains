export interface ShrinkageToleranceInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface ShrinkageToleranceResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'pct';
}

/**
 * Flags abnormal warehouse perishable weight shrinkage rates.
 */
export function evaluateShrinkageTolerance(input: ShrinkageToleranceInput): ShrinkageToleranceResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite shrinkage_tolerance_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 0 && effectiveValue <= 4.5;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((4.5 - effectiveValue).toFixed(2)),
    unit: 'pct',
  };
}
