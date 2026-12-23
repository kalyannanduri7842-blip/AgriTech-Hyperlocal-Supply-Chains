export interface HorecaMoqWeightInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface HorecaMoqWeightResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'kg';
}

/**
 * Validates minimum 10kg lot orders for wholesale fulfillment.
 */
export function evaluateHorecaMoqWeight(input: HorecaMoqWeightInput): HorecaMoqWeightResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite horeca_moq_weight_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 10 && effectiveValue <= 500;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((500 - effectiveValue).toFixed(2)),
    unit: 'kg',
  };
}
