import { verifyLeafyTtlHours } from '../../modules/sprint100/leafy-ttl-hours';

describe('verifyLeafyTtlHours', () => {
  it('passes valid leafy_ttl_hours_val inside [1, 14] hours', () => {
    const res = verifyLeafyTtlHours({ subjectId: 'inventory-100-a', measured: 7.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 14 and invalid inputs', () => {
    expect(verifyLeafyTtlHours({ subjectId: 'inventory-100-b', measured: 18.0 }).passed).toBe(false);
    expect(() => verifyLeafyTtlHours({ subjectId: '', measured: 7.5 })).toThrow('subjectId');
    expect(() => verifyLeafyTtlHours({ subjectId: 'inventory-100-c', measured: -3 })).toThrow('leafy_ttl_hours_val');
  });
});
