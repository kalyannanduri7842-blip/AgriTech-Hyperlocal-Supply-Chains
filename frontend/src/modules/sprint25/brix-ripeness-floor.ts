export interface BrixRipenessFloorInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface BrixRipenessFloorResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'brix';
}

/**
 * Verifies minimum natural sugar Brix % before export dispatch.
 */
export function evaluateBrixRipenessFloor(input: BrixRipenessFloorInput): BrixRipenessFloorResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite brix_ripeness_floor_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 14 && effectiveValue <= 24;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((24 - effectiveValue).toFixed(2)),
    unit: 'brix',
  };
}
