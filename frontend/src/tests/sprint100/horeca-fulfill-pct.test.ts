import { verifyHorecaFulfillPct } from '../../modules/sprint100/horeca-fulfill-pct';

describe('verifyHorecaFulfillPct', () => {
  it('passes valid horeca_fulfill_pct_val inside [96, 100] pct', () => {
    const res = verifyHorecaFulfillPct({ subjectId: 'marketplace-100-a', measured: 98.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 100 and invalid inputs', () => {
    expect(verifyHorecaFulfillPct({ subjectId: 'marketplace-100-b', measured: 104.0 }).passed).toBe(false);
    expect(() => verifyHorecaFulfillPct({ subjectId: '', measured: 98.0 })).toThrow('subjectId');
    expect(() => verifyHorecaFulfillPct({ subjectId: 'marketplace-100-c', measured: -3 })).toThrow('horeca_fulfill_pct_val');
  });
});
