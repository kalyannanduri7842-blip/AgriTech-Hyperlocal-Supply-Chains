import { evaluateKisanAcreageBound } from '../../modules/sprint25/kisan-acreage-bound';

describe('evaluateKisanAcreageBound', () => {
  it('approves nominal kisan_acreage_bound_score values inside [0.5, 250] acres', () => {
    const ok = evaluateKisanAcreageBound({ entityKey: 'farmers-101', observedMetric: 125.25 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 250 and rejects negative inputs', () => {
    const over = evaluateKisanAcreageBound({ entityKey: 'farmers-102', observedMetric: 312.38 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateKisanAcreageBound({ entityKey: '', observedMetric: 125.25 })).toThrow('entityKey');
    expect(() => evaluateKisanAcreageBound({ entityKey: 'farmers-103', observedMetric: -1 })).toThrow('kisan_acreage_bound_score');
  });
});
