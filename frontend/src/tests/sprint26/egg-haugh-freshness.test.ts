import { checkEggHaughFreshness } from '../../modules/sprint26/egg-haugh-freshness';

describe('checkEggHaughFreshness', () => {
  it('passes valid egg_haugh_freshness_val readings within [72, 100] haugh_u', () => {
    const res = checkEggHaughFreshness({ targetId: 'quality-26-a', reading: 86.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 100 and validates bounds', () => {
    expect(checkEggHaughFreshness({ targetId: 'quality-26-b', reading: 107.0 }).passed).toBe(false);
    expect(() => checkEggHaughFreshness({ targetId: '', reading: 86.0 })).toThrow('targetId');
    expect(() => checkEggHaughFreshness({ targetId: 'quality-26-c', reading: -2 })).toThrow('egg_haugh_freshness_val');
  });
});
