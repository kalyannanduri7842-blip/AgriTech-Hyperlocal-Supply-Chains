import { evaluateFoodMileCeiling } from '../../modules/sprint25/food-mile-ceiling';

describe('evaluateFoodMileCeiling', () => {
  it('approves nominal food_mile_ceiling_score values inside [5, 180] km', () => {
    const ok = evaluateFoodMileCeiling({ entityKey: 'sustainability-101', observedMetric: 92.5 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 180 and rejects negative inputs', () => {
    const over = evaluateFoodMileCeiling({ entityKey: 'sustainability-102', observedMetric: 223.75 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateFoodMileCeiling({ entityKey: '', observedMetric: 92.5 })).toThrow('entityKey');
    expect(() => evaluateFoodMileCeiling({ entityKey: 'sustainability-103', observedMetric: -1 })).toThrow('food_mile_ceiling_score');
  });
});
