import { verifyProbeVoltFloor } from '../../modules/sprint100/probe-volt-floor';

describe('verifyProbeVoltFloor', () => {
  it('passes valid probe_volt_floor_val inside [3.35, 4.2] volts', () => {
    const res = verifyProbeVoltFloor({ subjectId: 'iot-100-a', measured: 3.78 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 4.2 and invalid inputs', () => {
    expect(verifyProbeVoltFloor({ subjectId: 'iot-100-b', measured: 8.2 }).passed).toBe(false);
    expect(() => verifyProbeVoltFloor({ subjectId: '', measured: 3.78 })).toThrow('subjectId');
    expect(() => verifyProbeVoltFloor({ subjectId: 'iot-100-c', measured: -3 })).toThrow('probe_volt_floor_val');
  });
});
