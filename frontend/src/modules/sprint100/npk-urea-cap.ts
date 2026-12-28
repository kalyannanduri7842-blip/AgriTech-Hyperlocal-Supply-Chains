export interface NpkUreaCapParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface NpkUreaCapReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'kg_ha';
}

/**
 * Prevents excess urea runoff and groundwater nitrates.
 */
export function verifyNpkUreaCap(params: NpkUreaCapParams): NpkUreaCapReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid npk_urea_cap_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 20 && normalizedValue <= 180,
    ceilingMargin: Number((180 - normalizedValue).toFixed(2)),
    unit: 'kg_ha',
  };
}
