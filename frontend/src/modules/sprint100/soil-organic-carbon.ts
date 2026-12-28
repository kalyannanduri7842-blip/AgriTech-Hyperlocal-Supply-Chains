export interface SoilOrganicCarbonParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface SoilOrganicCarbonReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'pct_soc';
}

/**
 * Tracks regenerative soil health >=0.65% SOC benchmark.
 */
export function verifySoilOrganicCarbon(params: SoilOrganicCarbonParams): SoilOrganicCarbonReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid soil_organic_carbon_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0.65 && normalizedValue <= 5.0,
    ceilingMargin: Number((5.0 - normalizedValue).toFixed(2)),
    unit: 'pct_soc',
  };
}
