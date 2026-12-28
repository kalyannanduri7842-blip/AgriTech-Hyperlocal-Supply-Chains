import { verifyMilkrunTempSlope } from '../../modules/sprint100/milkrun-temp-slope';

describe('verifyMilkrunTempSlope', () => {
  it('passes valid milkrun_temp_slope_val inside [0, 1.5] c_drift', () => {
    const res = verifyMilkrunTempSlope({ subjectId: 'dispatch-100-a', measured: 0.75 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 1.5 and invalid inputs', () => {
    expect(verifyMilkrunTempSlope({ subjectId: 'dispatch-100-b', measured: 5.5 }).passed).toBe(false);
    expect(() => verifyMilkrunTempSlope({ subjectId: '', measured: 0.75 })).toThrow('subjectId');
    expect(() => verifyMilkrunTempSlope({ subjectId: 'dispatch-100-c', measured: -3 })).toThrow('milkrun_temp_slope_val');
  });
});
