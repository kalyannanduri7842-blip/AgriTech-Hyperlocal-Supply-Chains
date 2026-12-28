export interface PotatoSugarPctParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface PotatoSugarPctReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'pct_sugar';
}

/**
 * Ensures clean light golden chip-fry color grade.
 */
export function verifyPotatoSugarPct(params: PotatoSugarPctParams): PotatoSugarPctReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid potato_sugar_pct_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0.01 && normalizedValue <= 0.15,
    ceilingMargin: Number((0.15 - normalizedValue).toFixed(2)),
    unit: 'pct_sugar',
  };
}
