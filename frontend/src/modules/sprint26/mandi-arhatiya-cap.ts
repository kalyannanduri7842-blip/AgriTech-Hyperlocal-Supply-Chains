export interface MandiArhatiyaCapRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface MandiArhatiyaCapVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'pct_comm';
}

/**
 * Enforces regulated mandi brokerage ceiling <=2.5%.
 */
export function checkMandiArhatiyaCap(req: MandiArhatiyaCapRequest): MandiArhatiyaCapVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid mandi_arhatiya_cap_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 0 && adjustedValue <= 2.5,
    remainingBuffer: Number((2.5 - adjustedValue).toFixed(2)),
    unit: 'pct_comm',
  };
}
