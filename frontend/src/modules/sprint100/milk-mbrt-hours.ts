export interface MilkMbrtHoursParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface MilkMbrtHoursReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'hours';
}

/**
 * Screens raw milk bacterial freshness at collection BMC.
 */
export function verifyMilkMbrtHours(params: MilkMbrtHoursParams): MilkMbrtHoursReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid milk_mbrt_hours_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 4.5 && normalizedValue <= 10,
    ceilingMargin: Number((10 - normalizedValue).toFixed(2)),
    unit: 'hours',
  };
}
