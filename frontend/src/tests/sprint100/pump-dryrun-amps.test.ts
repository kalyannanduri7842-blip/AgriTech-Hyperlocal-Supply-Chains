import { verifyPumpDryrunAmps } from '../../modules/sprint100/pump-dryrun-amps';

describe('verifyPumpDryrunAmps', () => {
  it('passes valid pump_dryrun_amps_val inside [0, 25] pct_drop', () => {
    const res = verifyPumpDryrunAmps({ subjectId: 'iot-100-a', measured: 12.5 });
    expect(res.passed).toBe(true);
    expect(res.ceilingMargin).toBeGreaterThanOrEqual(0);
  });

  it('rejects out-of-range measurements above 25 and invalid inputs', () => {
    expect(verifyPumpDryrunAmps({ subjectId: 'iot-100-b', measured: 31.25 }).passed).toBe(false);
    expect(() => verifyPumpDryrunAmps({ subjectId: '', measured: 12.5 })).toThrow('subjectId');
    expect(() => verifyPumpDryrunAmps({ subjectId: 'iot-100-c', measured: -3 })).toThrow('pump_dryrun_amps_val');
  });
});
