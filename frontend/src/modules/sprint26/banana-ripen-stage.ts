export interface BananaRipenStageRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface BananaRipenStageVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'color_idx';
}

/**
 * Matches dispatch stage 3-5 ripeness to customer slot.
 */
export function checkBananaRipenStage(req: BananaRipenStageRequest): BananaRipenStageVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid banana_ripen_stage_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 3 && adjustedValue <= 5,
    remainingBuffer: Number((5 - adjustedValue).toFixed(2)),
    unit: 'color_idx',
  };
}
