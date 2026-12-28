import { verifyCrateWashTempC } from '../../modules/sprint100/crate-wash-temp-c';

describe('verifyCrateWashTempC', () => {
  it('passes valid crate_wash_temp_c_val inside [65, 85] C', () => {
    const res = verifyCrateWashTempC({ subjectId: 'hubs-100-a', measured: 75.0 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 85 and invalid inputs', () => {
    expect(verifyCrateWashTempC({ subjectId: 'hubs-100-b', measured: 90.0 }).passed).toBe(false);
    expect(() => verifyCrateWashTempC({ subjectId: '', measured: 75.0 })).toThrow('subjectId');
    expect(() => verifyCrateWashTempC({ subjectId: 'hubs-100-c', measured: -3 })).toThrow('crate_wash_temp_c_val');
  });
});
