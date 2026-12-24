export interface HailSensorImpactRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface HailSensorImpactVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'joules_m2';
}

/**
 * Detects verified hailstorm events for fast claim triage.
 */
export function checkHailSensorImpact(req: HailSensorImpactRequest): HailSensorImpactVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid hail_sensor_impact_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 1 && adjustedValue <= 40,
    remainingBuffer: Number((40 - adjustedValue).toFixed(2)),
    unit: 'joules_m2',
  };
}
