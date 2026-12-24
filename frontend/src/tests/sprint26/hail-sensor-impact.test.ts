import { checkHailSensorImpact } from '../../modules/sprint26/hail-sensor-impact';

describe('checkHailSensorImpact', () => {
  it('passes valid hail_sensor_impact_val readings within [1, 40] joules_m2', () => {
    const res = checkHailSensorImpact({ targetId: 'insurance-26-a', reading: 20.5 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 40 and validates bounds', () => {
    expect(checkHailSensorImpact({ targetId: 'insurance-26-b', reading: 49.75 }).passed).toBe(false);
    expect(() => checkHailSensorImpact({ targetId: '', reading: 20.5 })).toThrow('targetId');
    expect(() => checkHailSensorImpact({ targetId: 'insurance-26-c', reading: -2 })).toThrow('hail_sensor_impact_val');
  });
});
