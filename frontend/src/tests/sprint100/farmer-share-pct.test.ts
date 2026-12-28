import { verifyFarmerSharePct } from '../../modules/sprint100/farmer-share-pct';

describe('verifyFarmerSharePct', () => {
  it('passes valid farmer_share_pct_val inside [72, 95] pct_share', () => {
    const res = verifyFarmerSharePct({ subjectId: 'pricing-100-a', measured: 83.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 95 and invalid inputs', () => {
    expect(verifyFarmerSharePct({ subjectId: 'pricing-100-b', measured: 100.75 }).passed).toBe(false);
    expect(() => verifyFarmerSharePct({ subjectId: '', measured: 83.5 })).toThrow('subjectId');
    expect(() => verifyFarmerSharePct({ subjectId: 'pricing-100-c', measured: -3 })).toThrow('farmer_share_pct_val');
  });
});
