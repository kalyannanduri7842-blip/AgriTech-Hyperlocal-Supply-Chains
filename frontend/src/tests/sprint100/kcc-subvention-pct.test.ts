import { verifyKccSubventionPct } from '../../modules/sprint100/kcc-subvention-pct';

describe('verifyKccSubventionPct', () => {
  it('passes valid kcc_subvention_pct_val inside [85, 100] pct_ontime', () => {
    const res = verifyKccSubventionPct({ subjectId: 'payouts-100-a', measured: 92.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 100 and invalid inputs', () => {
    expect(verifyKccSubventionPct({ subjectId: 'payouts-100-b', measured: 104.0 }).passed).toBe(false);
    expect(() => verifyKccSubventionPct({ subjectId: '', measured: 92.5 })).toThrow('subjectId');
    expect(() => verifyKccSubventionPct({ subjectId: 'payouts-100-c', measured: -3 })).toThrow('kcc_subvention_pct_val');
  });
});
