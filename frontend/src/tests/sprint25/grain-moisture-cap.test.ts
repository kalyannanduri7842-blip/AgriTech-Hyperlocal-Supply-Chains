import { evaluateGrainMoistureCap } from '../../modules/sprint25/grain-moisture-cap';

describe('evaluateGrainMoistureCap', () => {
  it('approves nominal grain_moisture_cap_score values inside [8, 14] pct', () => {
    const ok = evaluateGrainMoistureCap({ entityKey: 'quality-101', observedMetric: 11.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 14 and rejects negative inputs', () => {
    const over = evaluateGrainMoistureCap({ entityKey: 'quality-102', observedMetric: 19.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateGrainMoistureCap({ entityKey: '', observedMetric: 11.0 })).toThrow('entityKey');
    expect(() => evaluateGrainMoistureCap({ entityKey: 'quality-103', observedMetric: -1 })).toThrow('grain_moisture_cap_score');
  });
});
