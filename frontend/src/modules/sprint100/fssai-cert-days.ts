export interface FssaiCertDaysParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface FssaiCertDaysReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'days_left';
}

/**
 * Maintains uninterrupted food safety compliance.
 */
export function verifyFssaiCertDays(params: FssaiCertDaysParams): FssaiCertDaysReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid fssai_cert_days_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 30 && normalizedValue <= 1825,
    ceilingMargin: Number((1825 - normalizedValue).toFixed(2)),
    unit: 'days_left',
  };
}
