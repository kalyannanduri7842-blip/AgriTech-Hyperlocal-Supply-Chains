import { checkUtrRetryBackoff } from '../../modules/sprint26/utr-retry-backoff';

describe('checkUtrRetryBackoff', () => {
  it('passes valid utr_retry_backoff_val readings within [5, 180] seconds', () => {
    const res = checkUtrRetryBackoff({ targetId: 'payouts-26-a', reading: 92.5 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 180 and validates bounds', () => {
    expect(checkUtrRetryBackoff({ targetId: 'payouts-26-b', reading: 223.75 }).passed).toBe(false);
    expect(() => checkUtrRetryBackoff({ targetId: '', reading: 92.5 })).toThrow('targetId');
    expect(() => checkUtrRetryBackoff({ targetId: 'payouts-26-c', reading: -2 })).toThrow('utr_retry_backoff_val');
  });
});
