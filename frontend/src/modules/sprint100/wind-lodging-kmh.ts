export interface WindLodgingKmhParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface WindLodgingKmhReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'kmh';
}

/**
 * Triggers proactive drone field damage survey runs.
 */
export function verifyWindLodgingKmh(params: WindLodgingKmhParams): WindLodgingKmhReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid wind_lodging_kmh_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0 && normalizedValue <= 55,
    ceilingMargin: Number((55 - normalizedValue).toFixed(2)),
    unit: 'kmh',
  };
}
