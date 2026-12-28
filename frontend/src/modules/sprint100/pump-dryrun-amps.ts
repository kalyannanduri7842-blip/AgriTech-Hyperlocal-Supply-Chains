export interface PumpDryrunAmpsParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface PumpDryrunAmpsReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'pct_drop';
}

/**
 * Protects rural pump windings from dry aquifer draw.
 */
export function verifyPumpDryrunAmps(params: PumpDryrunAmpsParams): PumpDryrunAmpsReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid pump_dryrun_amps_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 0 && normalizedValue <= 25,
    ceilingMargin: Number((25 - normalizedValue).toFixed(2)),
    unit: 'pct_drop',
  };
}
