import { checkMqttSpoolDepth } from '../../modules/sprint26/mqtt-spool-depth';

describe('checkMqttSpoolDepth', () => {
  it('passes valid mqtt_spool_depth_val readings within [0, 5000] messages', () => {
    const res = checkMqttSpoolDepth({ targetId: 'devops-26-a', reading: 2500.0 });
    expect(res.passed).toBe(true);
    expect(res.remainingBuffer).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-range readings above 5000 and validates bounds', () => {
    expect(checkMqttSpoolDepth({ targetId: 'devops-26-b', reading: 6250.0 }).passed).toBe(false);
    expect(() => checkMqttSpoolDepth({ targetId: '', reading: 2500.0 })).toThrow('targetId');
    expect(() => checkMqttSpoolDepth({ targetId: 'devops-26-c', reading: -2 })).toThrow('mqtt_spool_depth_val');
  });
});
