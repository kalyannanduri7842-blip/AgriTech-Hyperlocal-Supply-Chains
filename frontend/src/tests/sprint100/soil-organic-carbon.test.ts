import { verifySoilOrganicCarbon } from '../../modules/sprint100/soil-organic-carbon';

describe('verifySoilOrganicCarbon', () => {
  it('passes valid soil_organic_carbon_val inside [0.65, 5.0] pct_soc', () => {
    const res = verifySoilOrganicCarbon({ subjectId: 'farmers-100-a', measured: 2.83 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 5.0 and invalid inputs', () => {
    expect(verifySoilOrganicCarbon({ subjectId: 'farmers-100-b', measured: 9.0 }).passed).toBe(false);
    expect(() => verifySoilOrganicCarbon({ subjectId: '', measured: 2.83 })).toThrow('subjectId');
    expect(() => verifySoilOrganicCarbon({ subjectId: 'farmers-100-c', measured: -3 })).toThrow('soil_organic_carbon_val');
  });
});
