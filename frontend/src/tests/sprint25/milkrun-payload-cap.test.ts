import { evaluateMilkrunPayloadCap } from '../../modules/sprint25/milkrun-payload-cap';

describe('evaluateMilkrunPayloadCap', () => {
  it('approves nominal milkrun_payload_cap_score values inside [0.5, 3.5] tons', () => {
    const ok = evaluateMilkrunPayloadCap({ entityKey: 'dispatch-101', observedMetric: 2.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 3.5 and rejects negative inputs', () => {
    const over = evaluateMilkrunPayloadCap({ entityKey: 'dispatch-102', observedMetric: 8.5 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateMilkrunPayloadCap({ entityKey: '', observedMetric: 2.0 })).toThrow('entityKey');
    expect(() => evaluateMilkrunPayloadCap({ entityKey: 'dispatch-103', observedMetric: -1 })).toThrow('milkrun_payload_cap_score');
  });
});
