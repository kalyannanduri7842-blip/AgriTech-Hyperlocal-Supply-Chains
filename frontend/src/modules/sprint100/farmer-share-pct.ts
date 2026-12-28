export interface FarmerSharePctParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface FarmerSharePctReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'pct_share';
}

/**
 * Tracks AgriConnect middleman-compression impact KPI.
 */
export function verifyFarmerSharePct(params: FarmerSharePctParams): FarmerSharePctReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid farmer_share_pct_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 72 && normalizedValue <= 95,
    ceilingMargin: Number((95 - normalizedValue).toFixed(2)),
    unit: 'pct_share',
  };
}
