export interface GrainSiloCo2Params {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface GrainSiloCo2Report {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'ppm';
}

/**
 * Detects early insect/mold respiration spikes <900 PPM.
 */
export function verifyGrainSiloCo2(params: GrainSiloCo2Params): GrainSiloCo2Report {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid grain_silo_co2_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 350 && normalizedValue <= 900,
    ceilingMargin: Number((900 - normalizedValue).toFixed(2)),
    unit: 'ppm',
  };
}
