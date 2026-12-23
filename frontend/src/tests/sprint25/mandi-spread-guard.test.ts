import { evaluateMandiSpreadGuard } from '../../modules/sprint25/mandi-spread-guard';

describe('evaluateMandiSpreadGuard', () => {
  it('approves nominal mandi_spread_guard_score values inside [0, 22] pct_diff', () => {
    const ok = evaluateMandiSpreadGuard({ entityKey: 'pricing-101', observedMetric: 11.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 22 and rejects negative inputs', () => {
    const over = evaluateMandiSpreadGuard({ entityKey: 'pricing-102', observedMetric: 27.5 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateMandiSpreadGuard({ entityKey: '', observedMetric: 11.0 })).toThrow('entityKey');
    expect(() => evaluateMandiSpreadGuard({ entityKey: 'pricing-103', observedMetric: -1 })).toThrow('mandi_spread_guard_score');
  });
});
