import { checkMandiArhatiyaCap } from '../../modules/sprint26/mandi-arhatiya-cap';

describe('checkMandiArhatiyaCap', () => {
  it('passes valid mandi_arhatiya_cap_val readings within [0, 2.5] pct_comm', () => {
    const res = checkMandiArhatiyaCap({ targetId: 'payouts-26-a', reading: 1.25 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 2.5 and validates bounds', () => {
    expect(checkMandiArhatiyaCap({ targetId: 'payouts-26-b', reading: 6.5 }).passed).toBe(false);
    expect(() => checkMandiArhatiyaCap({ targetId: '', reading: 1.25 })).toThrow('targetId');
    expect(() => checkMandiArhatiyaCap({ targetId: 'payouts-26-c', reading: -2 })).toThrow('mandi_arhatiya_cap_val');
  });
});
