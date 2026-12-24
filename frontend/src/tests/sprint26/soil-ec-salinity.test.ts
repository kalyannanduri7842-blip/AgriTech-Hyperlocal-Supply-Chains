import { checkSoilEcSalinity } from '../../modules/sprint26/soil-ec-salinity';

describe('checkSoilEcSalinity', () => {
  it('passes valid soil_ec_salinity_val readings within [0.2, 2.5] dS_per_m', () => {
    const res = checkSoilEcSalinity({ targetId: 'farmers-26-a', reading: 1.35 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 2.5 and validates bounds', () => {
    expect(checkSoilEcSalinity({ targetId: 'farmers-26-b', reading: 6.5 }).passed).toBe(false);
    expect(() => checkSoilEcSalinity({ targetId: '', reading: 1.35 })).toThrow('targetId');
    expect(() => checkSoilEcSalinity({ targetId: 'farmers-26-c', reading: -2 })).toThrow('soil_ec_salinity_val');
  });
});
