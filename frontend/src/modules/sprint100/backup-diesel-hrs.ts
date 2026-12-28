export interface BackupDieselHrsParams {
  readonly subjectId: string;
  readonly measured: number;
  readonly deltaPct?: number;
}

export interface BackupDieselHrsReport {
  readonly subjectId: string;
  readonly normalizedValue: number;
  readonly passed: boolean;
  readonly ceilingMargin: number;
  readonly unit: 'hours';
}

/**
 * Guards stored perishables against rural grid outages.
 */
export function verifyBackupDieselHrs(params: BackupDieselHrsParams): BackupDieselHrsReport {
  if (!params.subjectId.trim()) {
    throw new Error('subjectId is required');
  }
  const delta = params.deltaPct ?? 0;
  if (!Number.isFinite(params.measured) || params.measured < 0 || !Number.isFinite(delta) || delta < -40) {
    throw new Error('Invalid backup_diesel_hrs_val measurement');
  }
  const normalizedValue = Number((params.measured * (1 + delta / 100)).toFixed(2));
  return {
    subjectId: params.subjectId.trim(),
    normalizedValue,
    passed: normalizedValue >= 48 && normalizedValue <= 240,
    ceilingMargin: Number((240 - normalizedValue).toFixed(2)),
    unit: 'hours',
  };
}
