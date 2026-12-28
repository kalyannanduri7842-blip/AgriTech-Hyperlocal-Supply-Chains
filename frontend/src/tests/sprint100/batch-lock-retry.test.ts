import { verifyBatchLockRetry } from '../../modules/sprint100/batch-lock-retry';

describe('verifyBatchLockRetry', () => {
  it('passes valid batch_lock_retry_val inside [0, 3] retries', () => {
    const res = verifyBatchLockRetry({ subjectId: 'db-100-a', measured: 1.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 3 and invalid inputs', () => {
    expect(verifyBatchLockRetry({ subjectId: 'db-100-b', measured: 7.0 }).passed).toBe(false);
    expect(() => verifyBatchLockRetry({ subjectId: '', measured: 1.5 })).toThrow('subjectId');
    expect(() => verifyBatchLockRetry({ subjectId: 'db-100-c', measured: -3 })).toThrow('batch_lock_retry_val');
  });
});
