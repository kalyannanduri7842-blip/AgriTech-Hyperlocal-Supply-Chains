export interface DarkstoreTurnHrsParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface DarkstoreTurnHrsReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'hours';
}

/**
 * Maximizes working-capital velocity & fresh quality.
 */
export function verifyDarkstoreTurnHrs(params: DarkstoreTurnHrsParams): DarkstoreTurnHrsReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid darkstore_turn_hrs_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 4 && normalizedValue <= 36,
    ceilingMargin: Number((36 - normalizedValue).toFixed(2)),
    unit: 'hours',
  };
}
