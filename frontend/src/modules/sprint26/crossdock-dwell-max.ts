export interface CrossdockDwellMaxRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface CrossdockDwellMaxVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'minutes';
}

/**
 * Prevents perishable cross-dock sitting past 120 minutes.
 */
export function checkCrossdockDwellMax(req: CrossdockDwellMaxRequest): CrossdockDwellMaxVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid crossdock_dwell_max_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 10 && adjustedValue <= 120,
    remainingBuffer: Number((120 - adjustedValue).toFixed(2)),
    unit: 'minutes',
  };
}
