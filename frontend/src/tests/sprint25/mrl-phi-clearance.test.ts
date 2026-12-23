import { evaluateMrlPhiClearance } from '../../modules/sprint25/mrl-phi-clearance';

describe('evaluateMrlPhiClearance', () => {
  it('approves nominal mrl_phi_clearance_score values inside [14, 90] days', () => {
    const ok = evaluateMrlPhiClearance({ entityKey: 'quality-101', observedMetric: 52.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 90 and rejects negative inputs', () => {
    const over = evaluateMrlPhiClearance({ entityKey: 'quality-102', observedMetric: 109.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateMrlPhiClearance({ entityKey: '', observedMetric: 52.0 })).toThrow('entityKey');
    expect(() => evaluateMrlPhiClearance({ entityKey: 'quality-103', observedMetric: -1 })).toThrow('mrl_phi_clearance_score');
  });
});
