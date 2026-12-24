import { checkOnionCureRh } from '../../modules/sprint26/onion-cure-rh';

describe('checkOnionCureRh', () => {
  it('passes valid onion_cure_rh_val readings within [55, 72] pct_rh', () => {
    const res = checkOnionCureRh({ targetId: 'quality-26-a', reading: 63.5 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 72 and validates bounds', () => {
    expect(checkOnionCureRh({ targetId: 'quality-26-b', reading: 76.25 }).passed).toBe(false);
    expect(() => checkOnionCureRh({ targetId: '', reading: 63.5 })).toThrow('targetId');
    expect(() => checkOnionCureRh({ targetId: 'quality-26-c', reading: -2 })).toThrow('onion_cure_rh_val');
  });
});
