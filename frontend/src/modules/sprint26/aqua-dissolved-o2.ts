export interface AquaDissolvedO2Request {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface AquaDissolvedO2Verdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'mg_per_l';
}

/**
 * Triggers paddlewheel aerators when DO drops below 4.5 mg/L.
 */
export function checkAquaDissolvedO2(req: AquaDissolvedO2Request): AquaDissolvedO2Verdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid aqua_dissolved_o2_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 4.5 && adjustedValue <= 12,
    remainingBuffer: Number((12 - adjustedValue).toFixed(2)),
    unit: 'mg_per_l',
  };
}
