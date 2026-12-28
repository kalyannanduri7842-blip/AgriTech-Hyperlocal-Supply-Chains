import { verifyDarkstoreTurnHrs } from '../../modules/sprint100/darkstore-turn-hrs';

describe('verifyDarkstoreTurnHrs', () => {
  it('passes valid darkstore_turn_hrs_val inside [4, 36] hours', () => {
    const res = verifyDarkstoreTurnHrs({ subjectId: 'analytics-100-a', measured: 20.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 36 and invalid inputs', () => {
    expect(verifyDarkstoreTurnHrs({ subjectId: 'analytics-100-b', measured: 44.0 }).passed).toBe(false);
    expect(() => verifyDarkstoreTurnHrs({ subjectId: '', measured: 20.0 })).toThrow('subjectId');
    expect(() => verifyDarkstoreTurnHrs({ subjectId: 'analytics-100-c', measured: -3 })).toThrow('darkstore_turn_hrs_val');
  });
});
