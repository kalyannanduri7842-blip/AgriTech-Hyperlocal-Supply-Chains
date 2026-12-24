import { checkKiranaVolumeTier } from '../../modules/sprint26/kirana-volume-tier';

describe('checkKiranaVolumeTier', () => {
  it('passes valid kirana_volume_tier_val readings within [50, 1000] kg_order', () => {
    const res = checkKiranaVolumeTier({ targetId: 'pricing-26-a', reading: 525.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 1000 and validates bounds', () => {
    expect(checkKiranaVolumeTier({ targetId: 'pricing-26-b', reading: 1237.5 }).passed).toBe(false);
    expect(() => checkKiranaVolumeTier({ targetId: '', reading: 525.0 })).toThrow('targetId');
    expect(() => checkKiranaVolumeTier({ targetId: 'pricing-26-c', reading: -2 })).toThrow('kirana_volume_tier_val');
  });
});
