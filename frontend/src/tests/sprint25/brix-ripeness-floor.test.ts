import { evaluateBrixRipenessFloor } from '../../modules/sprint25/brix-ripeness-floor';

describe('evaluateBrixRipenessFloor', () => {
  it('approves nominal brix_ripeness_floor_score values inside [14, 24] brix', () => {
    const ok = evaluateBrixRipenessFloor({ entityKey: 'quality-101', observedMetric: 19.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 24 and rejects negative inputs', () => {
    const over = evaluateBrixRipenessFloor({ entityKey: 'quality-102', observedMetric: 29.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateBrixRipenessFloor({ entityKey: '', observedMetric: 19.0 })).toThrow('entityKey');
    expect(() => evaluateBrixRipenessFloor({ entityKey: 'quality-103', observedMetric: -1 })).toThrow('brix_ripeness_floor_score');
  });
});
