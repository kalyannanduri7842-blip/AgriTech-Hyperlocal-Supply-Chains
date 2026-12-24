import { checkColdroomEthylene } from '../../modules/sprint26/coldroom-ethylene';

describe('checkColdroomEthylene', () => {
  it('passes valid coldroom_ethylene_val readings within [10, 150] ppm', () => {
    const res = checkColdroomEthylene({ targetId: 'quality-26-a', reading: 80.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 150 and validates bounds', () => {
    expect(checkColdroomEthylene({ targetId: 'quality-26-b', reading: 185.0 }).passed).toBe(false);
    expect(() => checkColdroomEthylene({ targetId: '', reading: 80.0 })).toThrow('targetId');
    expect(() => checkColdroomEthylene({ targetId: 'quality-26-c', reading: -2 })).toThrow('coldroom_ethylene_val');
  });
});
