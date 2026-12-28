export interface D2cDamageClaimParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface D2cDamageClaimReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'pct_claim';
}

/**
 * Tracks packhouse cushioning & cold-chain quality.
 */
export function verifyD2cDamageClaim(params: D2cDamageClaimParams): D2cDamageClaimReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid d2c_damage_claim_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0 && normalizedValue <= 1.8,
    ceilingMargin: Number((1.8 - normalizedValue).toFixed(2)),
    unit: 'pct_claim',
  };
}
