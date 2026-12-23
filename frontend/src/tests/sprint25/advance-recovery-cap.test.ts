import { evaluateAdvanceRecoveryCap } from '../../modules/sprint25/advance-recovery-cap';

describe('evaluateAdvanceRecoveryCap', () => {
  it('approves nominal advance_recovery_cap_score values inside [0, 25] pct', () => {
    const ok = evaluateAdvanceRecoveryCap({ entityKey: 'payouts-101', observedMetric: 12.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 25 and rejects negative inputs', () => {
    const over = evaluateAdvanceRecoveryCap({ entityKey: 'payouts-102', observedMetric: 31.25 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateAdvanceRecoveryCap({ entityKey: '', observedMetric: 12.5 })).toThrow('entityKey');
    expect(() => evaluateAdvanceRecoveryCap({ entityKey: 'payouts-103', observedMetric: -1 })).toThrow('advance_recovery_cap_score');
  });
});
