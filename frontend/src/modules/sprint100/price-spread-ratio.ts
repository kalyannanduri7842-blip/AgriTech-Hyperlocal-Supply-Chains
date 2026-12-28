export interface PriceSpreadRatioParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface PriceSpreadRatioReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'pct_gm';
}

/**
 * Balances farmer upside with unit-economics health.
 */
export function verifyPriceSpreadRatio(params: PriceSpreadRatioParams): PriceSpreadRatioReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid price_spread_ratio_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 12 && normalizedValue <= 24,
    ceilingMargin: Number((24 - normalizedValue).toFixed(2)),
    unit: 'pct_gm',
  };
}
