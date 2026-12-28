export interface NoTillAcrePctParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface NoTillAcrePctReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'pct';
}

/**
 * Monitors verified regional air-quality carbon impact.
 */
export function verifyNoTillAcrePct(params: NoTillAcrePctParams): NoTillAcrePctReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid no_till_acre_pct_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 80 && normalizedValue <= 100,
    ceilingMargin: Number((100 - normalizedValue).toFixed(2)),
    unit: 'pct',
  };
}
