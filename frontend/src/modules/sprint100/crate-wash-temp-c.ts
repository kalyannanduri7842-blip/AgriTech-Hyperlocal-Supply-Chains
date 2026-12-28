export interface CrateWashTempCParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface CrateWashTempCReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'C';
}

/**
 * Prevents cross-lot fungal spoilage inside shared bins.
 */
export function verifyCrateWashTempC(params: CrateWashTempCParams): CrateWashTempCReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid crate_wash_temp_c_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 65 && normalizedValue <= 85,
    ceilingMargin: Number((85 - normalizedValue).toFixed(2)),
    unit: 'C',
  };
}
