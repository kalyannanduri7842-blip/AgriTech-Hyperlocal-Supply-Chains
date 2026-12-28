import { verifyMilkMbrtHours } from '../../modules/sprint100/milk-mbrt-hours';

describe('verifyMilkMbrtHours', () => {
  it('passes valid milk_mbrt_hours_val inside [4.5, 10] hours', () => {
    const res = verifyMilkMbrtHours({ subjectId: 'quality-100-a', measured: 7.25 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 10 and invalid inputs', () => {
    expect(verifyMilkMbrtHours({ subjectId: 'quality-100-b', measured: 14.0 }).passed).toBe(false);
    expect(() => verifyMilkMbrtHours({ subjectId: '', measured: 7.25 })).toThrow('subjectId');
    expect(() => verifyMilkMbrtHours({ subjectId: 'quality-100-c', measured: -3 })).toThrow('milk_mbrt_hours_val');
  });
});
