export interface KiranaVolumeTierRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface KiranaVolumeTierVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'kg_order';
}

/**
 * Unlocks wholesale rebates above 50 kg daily procurement.
 */
export function checkKiranaVolumeTier(req: KiranaVolumeTierRequest): KiranaVolumeTierVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid kirana_volume_tier_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 50 && adjustedValue <= 1000,
    remainingBuffer: Number((1000 - adjustedValue).toFixed(2)),
    unit: 'kg_order',
  };
}
