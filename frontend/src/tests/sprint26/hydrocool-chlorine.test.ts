import { checkHydrocoolChlorine } from '../../modules/sprint26/hydrocool-chlorine';

describe('checkHydrocoolChlorine', () => {
  it('passes valid hydrocool_chlorine_val readings within [50, 150] ppm', () => {
    const res = checkHydrocoolChlorine({ targetId: 'hubs-26-a', reading: 100.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 150 and validates bounds', () => {
    expect(checkHydrocoolChlorine({ targetId: 'hubs-26-b', reading: 175.0 }).passed).toBe(false);
    expect(() => checkHydrocoolChlorine({ targetId: '', reading: 100.0 })).toThrow('targetId');
    expect(() => checkHydrocoolChlorine({ targetId: 'hubs-26-c', reading: -2 })).toThrow('hydrocool_chlorine_val');
  });
});
