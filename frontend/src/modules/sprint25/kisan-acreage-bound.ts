export interface KisanAcreageBoundInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface KisanAcreageBoundResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'acres';
}

/**
 * Validates registered orchard/crop parcel size bounds.
 */
export function evaluateKisanAcreageBound(input: KisanAcreageBoundInput): KisanAcreageBoundResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite kisan_acreage_bound_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 0.5 && effectiveValue <= 250;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((250 - effectiveValue).toFixed(2)),
    unit: 'acres',
  };
}
