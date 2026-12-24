export interface DefrostSpikeCapRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface DefrostSpikeCapVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'mins';
}

/**
 * Caps temporary defrost air spikes cleanly under 20 mins.
 */
export function checkDefrostSpikeCap(req: DefrostSpikeCapRequest): DefrostSpikeCapVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid defrost_spike_cap_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 5 && adjustedValue <= 20,
    remainingBuffer: Number((20 - adjustedValue).toFixed(2)),
    unit: 'mins',
  };
}
