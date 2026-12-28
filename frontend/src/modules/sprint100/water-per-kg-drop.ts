export interface WaterPerKgDropParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface WaterPerKgDropReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'l_per_kg';
}

/**
 * Tracks liter water footprint per kg fresh produce.
 */
export function verifyWaterPerKgDrop(params: WaterPerKgDropParams): WaterPerKgDropReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid water_per_kg_drop_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 40 && normalizedValue <= 450,
    ceilingMargin: Number((450 - normalizedValue).toFixed(2)),
    unit: 'l_per_kg',
  };
}
