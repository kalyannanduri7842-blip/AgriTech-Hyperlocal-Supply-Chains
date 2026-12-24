import { checkScaleZeroDrift } from '../../modules/sprint26/scale-zero-drift';

describe('checkScaleZeroDrift', () => {
  it('passes valid scale_zero_drift_val readings within [0, 100] grams_err', () => {
    const res = checkScaleZeroDrift({ targetId: 'hubs-26-a', reading: 50.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 100 and validates bounds', () => {
    expect(checkScaleZeroDrift({ targetId: 'hubs-26-b', reading: 125.0 }).passed).toBe(false);
    expect(() => checkScaleZeroDrift({ targetId: '', reading: 50.0 })).toThrow('targetId');
    expect(() => checkScaleZeroDrift({ targetId: 'hubs-26-c', reading: -2 })).toThrow('scale_zero_drift_val');
  });
});
