export interface GddHeatmapVarParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface GddHeatmapVarReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'days_err';
}

/**
 * Keeps harvest date window prediction within +/-4d.
 */
export function verifyGddHeatmapVar(params: GddHeatmapVarParams): GddHeatmapVarReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid gdd_heatmap_var_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0 && normalizedValue <= 4,
    ceilingMargin: Number((4 - normalizedValue).toFixed(2)),
    unit: 'days_err',
  };
}
