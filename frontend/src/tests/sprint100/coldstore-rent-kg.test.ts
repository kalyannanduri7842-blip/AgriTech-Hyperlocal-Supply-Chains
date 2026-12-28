import { verifyColdstoreRentKg } from '../../modules/sprint100/coldstore-rent-kg';

describe('verifyColdstoreRentKg', () => {
  it('passes valid coldstore_rent_kg_val inside [0.5, 3.5] inr_kg', () => {
    const res = verifyColdstoreRentKg({ subjectId: 'pricing-100-a', measured: 2.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 3.5 and invalid inputs', () => {
    expect(verifyColdstoreRentKg({ subjectId: 'pricing-100-b', measured: 7.5 }).passed).toBe(false);
    expect(() => verifyColdstoreRentKg({ subjectId: '', measured: 2.0 })).toThrow('subjectId');
    expect(() => verifyColdstoreRentKg({ subjectId: 'pricing-100-c', measured: -3 })).toThrow('coldstore_rent_kg_val');
  });
});
