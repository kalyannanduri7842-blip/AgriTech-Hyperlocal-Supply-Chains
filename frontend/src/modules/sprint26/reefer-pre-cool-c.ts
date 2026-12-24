export interface ReeferPreCoolCRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface ReeferPreCoolCVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'C';
}

/**
 * Requires empty reefer trailer <=6C prior to dock load.
 */
export function checkReeferPreCoolC(req: ReeferPreCoolCRequest): ReeferPreCoolCVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid reefer_pre_cool_c_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 0 && adjustedValue <= 6,
    remainingBuffer: Number((6 - adjustedValue).toFixed(2)),
    unit: 'C',
  };
}
