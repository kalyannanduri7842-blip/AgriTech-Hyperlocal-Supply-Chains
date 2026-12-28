import { verifyEvSocReturnPct } from '../../modules/sprint100/ev-soc-return-pct';

describe('verifyEvSocReturnPct', () => {
  it('passes valid ev_soc_return_pct_val inside [15, 100] pct_soc', () => {
    const res = verifyEvSocReturnPct({ subjectId: 'dispatch-100-a', measured: 57.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 100 and invalid inputs', () => {
    expect(verifyEvSocReturnPct({ subjectId: 'dispatch-100-b', measured: 121.25 }).passed).toBe(false);
    expect(() => verifyEvSocReturnPct({ subjectId: '', measured: 57.5 })).toThrow('subjectId');
    expect(() => verifyEvSocReturnPct({ subjectId: 'dispatch-100-c', measured: -3 })).toThrow('ev_soc_return_pct_val');
  });
});
