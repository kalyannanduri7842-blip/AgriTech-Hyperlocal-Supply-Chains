export interface GrainMoistureCapInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface GrainMoistureCapResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'pct';
}

/**
 * Rejects un-dried grain lots above 14% safe storage moisture.
 */
export function evaluateGrainMoistureCap(input: GrainMoistureCapInput): GrainMoistureCapResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite grain_moisture_cap_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 8 && effectiveValue <= 14;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((14 - effectiveValue).toFixed(2)),
    unit: 'pct',
  };
}
