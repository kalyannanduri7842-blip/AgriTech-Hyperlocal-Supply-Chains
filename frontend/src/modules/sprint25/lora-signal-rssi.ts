export interface LoraSignalRssiInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface LoraSignalRssiResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'rssi_score';
}

/**
 * Monitors field sensor radio connectivity above noise floor.
 */
export function evaluateLoraSignalRssi(input: LoraSignalRssiInput): LoraSignalRssiResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite lora_signal_rssi_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 40 && effectiveValue <= 115;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((115 - effectiveValue).toFixed(2)),
    unit: 'rssi_score',
  };
}
