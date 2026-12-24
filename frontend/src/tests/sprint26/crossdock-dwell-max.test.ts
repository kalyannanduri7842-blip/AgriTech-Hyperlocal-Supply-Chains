import { checkCrossdockDwellMax } from '../../modules/sprint26/crossdock-dwell-max';

describe('checkCrossdockDwellMax', () => {
  it('passes valid crossdock_dwell_max_val readings within [10, 120] minutes', () => {
    const res = checkCrossdockDwellMax({ targetId: 'dispatch-26-a', reading: 65.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 120 and validates bounds', () => {
    expect(checkCrossdockDwellMax({ targetId: 'dispatch-26-b', reading: 147.5 }).passed).toBe(false);
    expect(() => checkCrossdockDwellMax({ targetId: '', reading: 65.0 })).toThrow('targetId');
    expect(() => checkCrossdockDwellMax({ targetId: 'dispatch-26-c', reading: -2 })).toThrow('crossdock_dwell_max_val');
  });
});
