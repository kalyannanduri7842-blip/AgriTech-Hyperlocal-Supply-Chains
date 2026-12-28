export interface MilkrunTempSlopeParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface MilkrunTempSlopeReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'c_drift';
}

/**
 * Detects torn insulated door seals mid-route.
 */
export function verifyMilkrunTempSlope(params: MilkrunTempSlopeParams): MilkrunTempSlopeReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid milkrun_temp_slope_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0 && normalizedValue <= 1.5,
    ceilingMargin: Number((1.5 - normalizedValue).toFixed(2)),
    unit: 'c_drift',
  };
}
