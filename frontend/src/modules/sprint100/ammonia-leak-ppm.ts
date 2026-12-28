export interface AmmoniaLeakPpmParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface AmmoniaLeakPpmReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'ppm';
}

/**
 * Protects cold-room staff and stored inventory safety.
 */
export function verifyAmmoniaLeakPpm(params: AmmoniaLeakPpmParams): AmmoniaLeakPpmReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid ammonia_leak_ppm_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0 && normalizedValue <= 25,
    ceilingMargin: Number((25 - normalizedValue).toFixed(2)),
    unit: 'ppm',
  };
}
