export interface SprayLogGeotagRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface SprayLogGeotagVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'meters';
}

/**
 * Requires GPS fix accuracy <=25m for trace compliance.
 */
export function checkSprayLogGeotag(req: SprayLogGeotagRequest): SprayLogGeotagVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid spray_log_geotag_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 1 && adjustedValue <= 25,
    remainingBuffer: Number((25 - adjustedValue).toFixed(2)),
    unit: 'meters',
  };
}
