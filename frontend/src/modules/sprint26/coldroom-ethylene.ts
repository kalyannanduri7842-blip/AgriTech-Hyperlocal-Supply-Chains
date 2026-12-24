export interface ColdroomEthyleneRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface ColdroomEthyleneVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'ppm';
}

/**
 * Monitors controlled ripening ppm inside target thresholds.
 */
export function checkColdroomEthylene(req: ColdroomEthyleneRequest): ColdroomEthyleneVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid coldroom_ethylene_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 10 && adjustedValue <= 150,
    remainingBuffer: Number((150 - adjustedValue).toFixed(2)),
    unit: 'ppm',
  };
}
