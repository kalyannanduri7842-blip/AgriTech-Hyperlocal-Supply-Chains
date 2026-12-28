export interface QrChainHopsParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface QrChainHopsReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'hops';
}

/**
 * Ensures 3-6 verified custody scans per retail crate.
 */
export function verifyQrChainHops(params: QrChainHopsParams): QrChainHopsReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid qr_chain_hops_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 3 && normalizedValue <= 6,
    ceilingMargin: Number((6 - normalizedValue).toFixed(2)),
    unit: 'hops',
  };
}
