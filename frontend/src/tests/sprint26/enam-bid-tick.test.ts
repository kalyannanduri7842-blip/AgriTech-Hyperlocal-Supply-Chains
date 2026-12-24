import { checkEnamBidTick } from '../../modules/sprint26/enam-bid-tick';

describe('checkEnamBidTick', () => {
  it('passes valid enam_bid_tick_val readings within [5, 100] inr_tick', () => {
    const res = checkEnamBidTick({ targetId: 'pricing-26-a', reading: 52.5 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 100 and validates bounds', () => {
    expect(checkEnamBidTick({ targetId: 'pricing-26-b', reading: 123.75 }).passed).toBe(false);
    expect(() => checkEnamBidTick({ targetId: '', reading: 52.5 })).toThrow('targetId');
    expect(() => checkEnamBidTick({ targetId: 'pricing-26-c', reading: -2 })).toThrow('enam_bid_tick_val');
  });
});
