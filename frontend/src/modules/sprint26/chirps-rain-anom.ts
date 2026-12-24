export interface ChirpsRainAnomRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface ChirpsRainAnomVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'pct_dev';
}

/**
 * Monitors seasonal rainfall variance within +/-25% norm.
 */
export function checkChirpsRainAnom(req: ChirpsRainAnomRequest): ChirpsRainAnomVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid chirps_rain_anom_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 0 && adjustedValue <= 25,
    remainingBuffer: Number((25 - adjustedValue).toFixed(2)),
    unit: 'pct_dev',
  };
}
