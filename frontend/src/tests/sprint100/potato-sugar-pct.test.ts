import { verifyPotatoSugarPct } from '../../modules/sprint100/potato-sugar-pct';

describe('verifyPotatoSugarPct', () => {
  it('passes valid potato_sugar_pct_val inside [0.01, 0.15] pct_sugar', () => {
    const res = verifyPotatoSugarPct({ subjectId: 'quality-100-a', measured: 0.08 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 0.15 and invalid inputs', () => {
    expect(verifyPotatoSugarPct({ subjectId: 'quality-100-b', measured: 4.15 }).passed).toBe(false);
    expect(() => verifyPotatoSugarPct({ subjectId: '', measured: 0.08 })).toThrow('subjectId');
    expect(() => verifyPotatoSugarPct({ subjectId: 'quality-100-c', measured: -3 })).toThrow('potato_sugar_pct_val');
  });
});
