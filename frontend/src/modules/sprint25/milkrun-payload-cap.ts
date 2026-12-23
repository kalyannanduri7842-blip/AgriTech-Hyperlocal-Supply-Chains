export interface MilkrunPayloadCapInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface MilkrunPayloadCapResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'tons';
}

/**
 * Prevents overloading rural collection vans on poor roads.
 */
export function evaluateMilkrunPayloadCap(input: MilkrunPayloadCapInput): MilkrunPayloadCapResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite milkrun_payload_cap_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 0.5 && effectiveValue <= 3.5;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((3.5 - effectiveValue).toFixed(2)),
    unit: 'tons',
  };
}
