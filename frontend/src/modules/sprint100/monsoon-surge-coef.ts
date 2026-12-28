export interface MonsoonSurgeCoefParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface MonsoonSurgeCoefReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'factor';
}

/**
 * Prevents over-ordering ultra-short-TTL greens in rain.
 */
export function verifyMonsoonSurgeCoef(params: MonsoonSurgeCoefParams): MonsoonSurgeCoefReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid monsoon_surge_coef_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 1.0 && normalizedValue <= 1.5,
    ceilingMargin: Number((1.5 - normalizedValue).toFixed(2)),
    unit: 'factor',
  };
}
