import { verifyNoTillAcrePct } from '../../modules/sprint100/no-till-acre-pct';

describe('verifyNoTillAcrePct', () => {
  it('passes valid no_till_acre_pct_val inside [80, 100] pct', () => {
    const res = verifyNoTillAcrePct({ subjectId: 'sustain-100-a', measured: 90.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 100 and invalid inputs', () => {
    expect(verifyNoTillAcrePct({ subjectId: 'sustain-100-b', measured: 105.0 }).passed).toBe(false);
    expect(() => verifyNoTillAcrePct({ subjectId: '', measured: 90.0 })).toThrow('subjectId');
    expect(() => verifyNoTillAcrePct({ subjectId: 'sustain-100-c', measured: -3 })).toThrow('no_till_acre_pct_val');
  });
});
