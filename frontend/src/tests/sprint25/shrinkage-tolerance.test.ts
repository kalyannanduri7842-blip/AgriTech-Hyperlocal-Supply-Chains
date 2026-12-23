import { evaluateShrinkageTolerance } from '../../modules/sprint25/shrinkage-tolerance';

describe('evaluateShrinkageTolerance', () => {
  it('approves nominal shrinkage_tolerance_score values inside [0, 4.5] pct', () => {
    const ok = evaluateShrinkageTolerance({ entityKey: 'inventory-101', observedMetric: 2.25 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 4.5 and rejects negative inputs', () => {
    const over = evaluateShrinkageTolerance({ entityKey: 'inventory-102', observedMetric: 9.5 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateShrinkageTolerance({ entityKey: '', observedMetric: 2.25 })).toThrow('entityKey');
    expect(() => evaluateShrinkageTolerance({ entityKey: 'inventory-103', observedMetric: -1 })).toThrow('shrinkage_tolerance_score');
  });
});
