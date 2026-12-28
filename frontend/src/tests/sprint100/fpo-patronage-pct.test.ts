import { verifyFpoPatronagePct } from '../../modules/sprint100/fpo-patronage-pct';

describe('verifyFpoPatronagePct', () => {
  it('passes valid fpo_patronage_pct_val inside [80, 98] pct', () => {
    const res = verifyFpoPatronagePct({ subjectId: 'payouts-100-a', measured: 89.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 98 and invalid inputs', () => {
    expect(verifyFpoPatronagePct({ subjectId: 'payouts-100-b', measured: 102.5 }).passed).toBe(false);
    expect(() => verifyFpoPatronagePct({ subjectId: '', measured: 89.0 })).toThrow('subjectId');
    expect(() => verifyFpoPatronagePct({ subjectId: 'payouts-100-c', measured: -3 })).toThrow('fpo_patronage_pct_val');
  });
});
