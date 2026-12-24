import { checkCullSalvagePct } from '../../modules/sprint26/cull-salvage-pct';

describe('checkCullSalvagePct', () => {
  it('passes valid cull_salvage_pct_val readings within [60, 100] pct', () => {
    const res = checkCullSalvagePct({ targetId: 'analytics-26-a', reading: 80.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 100 and validates bounds', () => {
    expect(checkCullSalvagePct({ targetId: 'analytics-26-b', reading: 110.0 }).passed).toBe(false);
    expect(() => checkCullSalvagePct({ targetId: '', reading: 80.0 })).toThrow('targetId');
    expect(() => checkCullSalvagePct({ targetId: 'analytics-26-c', reading: -2 })).toThrow('cull_salvage_pct_val');
  });
});
