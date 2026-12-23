export interface ReeferTempEnvelopeInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface ReeferTempEnvelopeResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'C';
}

/**
 * Enforces 2C-8C continuous horticultural chilled transport.
 */
export function evaluateReeferTempEnvelope(input: ReeferTempEnvelopeInput): ReeferTempEnvelopeResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite reefer_temp_envelope_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 2 && effectiveValue <= 8;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((8 - effectiveValue).toFixed(2)),
    unit: 'C',
  };
}
