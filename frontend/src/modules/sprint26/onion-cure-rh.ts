export interface OnionCureRhRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface OnionCureRhVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'pct_rh';
}

/**
 * Prevents bulb neck-rot by keeping warehouse RH <=72%.
 */
export function checkOnionCureRh(req: OnionCureRhRequest): OnionCureRhVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid onion_cure_rh_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 55 && adjustedValue <= 72,
    remainingBuffer: Number((72 - adjustedValue).toFixed(2)),
    unit: 'pct_rh',
  };
}
