export interface ColdstoreRentKgParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface ColdstoreRentKgReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'inr_kg';
}

/**
 * Keeps grower post-harvest holding economics viable.
 */
export function verifyColdstoreRentKg(params: ColdstoreRentKgParams): ColdstoreRentKgReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid coldstore_rent_kg_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0.5 && normalizedValue <= 3.5,
    ceilingMargin: Number((3.5 - normalizedValue).toFixed(2)),
    unit: 'inr_kg',
  };
}
