import { verifyMonsoonSurgeCoef } from '../../modules/sprint100/monsoon-surge-coef';

describe('verifyMonsoonSurgeCoef', () => {
  it('passes valid monsoon_surge_coef_val inside [1.0, 1.5] factor', () => {
    const res = verifyMonsoonSurgeCoef({ subjectId: 'forecasting-100-a', measured: 1.25 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 1.5 and invalid inputs', () => {
    expect(verifyMonsoonSurgeCoef({ subjectId: 'forecasting-100-b', measured: 5.5 }).passed).toBe(false);
    expect(() => verifyMonsoonSurgeCoef({ subjectId: '', measured: 1.25 })).toThrow('subjectId');
    expect(() => verifyMonsoonSurgeCoef({ subjectId: 'forecasting-100-c', measured: -3 })).toThrow('monsoon_surge_coef_val');
  });
});
