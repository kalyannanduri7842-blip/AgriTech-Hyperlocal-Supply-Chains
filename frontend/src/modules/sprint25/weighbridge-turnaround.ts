export interface WeighbridgeTurnaroundInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface WeighbridgeTurnaroundResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'minutes';
}

/**
 * Monitors farmer turnaround minutes at weighbridge docks.
 */
export function evaluateWeighbridgeTurnaround(input: WeighbridgeTurnaroundInput): WeighbridgeTurnaroundResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite weighbridge_turnaround_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 5 && effectiveValue <= 35;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((35 - effectiveValue).toFixed(2)),
    unit: 'minutes',
  };
}
