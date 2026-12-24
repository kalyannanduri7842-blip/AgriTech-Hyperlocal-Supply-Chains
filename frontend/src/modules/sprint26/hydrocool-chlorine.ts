export interface HydrocoolChlorineRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface HydrocoolChlorineVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'ppm';
}

/**
 * Keeps wash-water free chlorine inside 50-150 PPM.
 */
export function checkHydrocoolChlorine(req: HydrocoolChlorineRequest): HydrocoolChlorineVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid hydrocool_chlorine_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 50 && adjustedValue <= 150,
    remainingBuffer: Number((150 - adjustedValue).toFixed(2)),
    unit: 'ppm',
  };
}
