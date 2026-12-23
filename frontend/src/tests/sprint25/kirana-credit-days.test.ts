import { evaluateKiranaCreditDays } from '../../modules/sprint25/kirana-credit-days';

describe('evaluateKiranaCreditDays', () => {
  it('approves nominal kirana_credit_days_score values inside [1, 14] days', () => {
    const ok = evaluateKiranaCreditDays({ entityKey: 'marketplace-101', observedMetric: 7.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 14 and rejects negative inputs', () => {
    const over = evaluateKiranaCreditDays({ entityKey: 'marketplace-102', observedMetric: 19.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateKiranaCreditDays({ entityKey: '', observedMetric: 7.5 })).toThrow('entityKey');
    expect(() => evaluateKiranaCreditDays({ entityKey: 'marketplace-103', observedMetric: -1 })).toThrow('kirana_credit_days_score');
  });
});
