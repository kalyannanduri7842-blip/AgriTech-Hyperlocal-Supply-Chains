import { verifyWindLodgingKmh } from '../../modules/sprint100/wind-lodging-kmh';

describe('verifyWindLodgingKmh', () => {
  it('passes valid wind_lodging_kmh_val inside [0, 55] kmh', () => {
    const res = verifyWindLodgingKmh({ subjectId: 'insurance-100-a', measured: 27.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 55 and invalid inputs', () => {
    expect(verifyWindLodgingKmh({ subjectId: 'insurance-100-b', measured: 68.75 }).passed).toBe(false);
    expect(() => verifyWindLodgingKmh({ subjectId: '', measured: 27.5 })).toThrow('subjectId');
    expect(() => verifyWindLodgingKmh({ subjectId: 'insurance-100-c', measured: -3 })).toThrow('wind_lodging_kmh_val');
  });
});
