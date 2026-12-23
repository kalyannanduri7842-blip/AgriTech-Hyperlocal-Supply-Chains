export interface DrySpellTriggerInput {
  readonly entityKey: string;
  readonly observedMetric: number;
  readonly modifierRate?: number;
}

export interface DrySpellTriggerResult {
  readonly entityKey: string;
  readonly effectiveValue: number;
  readonly compliant: boolean;
  readonly headroom: number;
  readonly unit: 'dry_days';
}

/**
 * Detects prolonged moisture stress days triggering claim review.
 */
export function evaluateDrySpellTrigger(input: DrySpellTriggerInput): DrySpellTriggerResult {
  if (!input.entityKey.trim()) {
    throw new Error('entityKey must not be blank');
  }
  const mod = input.modifierRate ?? 0;
  if (!Number.isFinite(input.observedMetric) || input.observedMetric < 0 || !Number.isFinite(mod) || mod < 0) {
    throw new Error('Invalid negative or non-finite dry_spell_trigger_score parameter');
  }
  const effectiveValue = Number((input.observedMetric * (1 + mod)).toFixed(2));
  const compliant = effectiveValue >= 10 && effectiveValue <= 45;
  return {
    entityKey: input.entityKey.trim(),
    effectiveValue,
    compliant,
    headroom: Number((45 - effectiveValue).toFixed(2)),
    unit: 'dry_days',
  };
}
