import { checkSolarPumpPf } from '../../modules/sprint26/solar-pump-pf';

describe('checkSolarPumpPf', () => {
  it('passes valid solar_pump_pf_val readings within [82, 100] pct_eff', () => {
    const res = checkSolarPumpPf({ targetId: 'sustain-26-a', reading: 91.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 100 and validates bounds', () => {
    expect(checkSolarPumpPf({ targetId: 'sustain-26-b', reading: 104.5 }).passed).toBe(false);
    expect(() => checkSolarPumpPf({ targetId: '', reading: 91.0 })).toThrow('targetId');
    expect(() => checkSolarPumpPf({ targetId: 'sustain-26-c', reading: -2 })).toThrow('solar_pump_pf_val');
  });
});
