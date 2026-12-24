export interface MqttSpoolDepthRequest {
  readonly targetId: string;
  readonly reading: number;
  readonly adjustmentPct?: number;
}

export interface MqttSpoolDepthVerdict {
  readonly targetId: string;
  readonly adjustedValue: number;
  readonly passed: boolean;
  readonly remainingBuffer: number;
  readonly unit: 'messages';
}

/**
 * Monitors buffered local MQTT points prior to sync flush.
 */
export function checkMqttSpoolDepth(req: MqttSpoolDepthRequest): MqttSpoolDepthVerdict {
  if (!req.targetId.trim()) {
    throw new Error('targetId is required');
  }
  const adj = req.adjustmentPct ?? 0;
  if (!Number.isFinite(req.reading) || req.reading < 0 || !Number.isFinite(adj) || adj < -50) {
    throw new Error('Invalid mqtt_spool_depth_val reading');
  }
  const adjustedValue = Number((req.reading * (1 + adj / 100)).toFixed(2));
  return {
    targetId: req.targetId.trim(),
    adjustedValue,
    passed: adjustedValue >= 0 && adjustedValue <= 5000,
    remainingBuffer: Number((5000 - adjustedValue).toFixed(2)),
    unit: 'messages',
  };
}
