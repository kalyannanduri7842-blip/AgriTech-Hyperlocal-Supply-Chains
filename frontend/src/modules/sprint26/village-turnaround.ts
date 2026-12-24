export interface VillageTurnaroundRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface VillageTurnaroundVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'minutes';
}

/**
 * Keeps village collection van stops inside 25 minutes.
 */
export function checkVillageTurnaround(req: VillageTurnaroundRequest): VillageTurnaroundVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid village_turnaround_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 5 && adjustedValue <= 25,
    remainingBuffer: Number((25 - adjustedValue).toFixed(2)),
    unit: 'minutes',
  };
}
