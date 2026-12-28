export interface ProbeVoltFloorParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface ProbeVoltFloorReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'volts';
}

/**
 * Schedules cell replacement ahead of monsoon outage.
 */
export function verifyProbeVoltFloor(params: ProbeVoltFloorParams): ProbeVoltFloorReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid probe_volt_floor_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 3.35 && normalizedValue <= 4.2,
    ceilingMargin: Number((4.2 - normalizedValue).toFixed(2)),
    unit: 'volts',
  };
}
