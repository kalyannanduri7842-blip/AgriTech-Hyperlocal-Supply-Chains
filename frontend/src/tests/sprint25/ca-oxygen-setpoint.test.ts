import { evaluateCaOxygenSetpoint } from '../../modules/sprint25/ca-oxygen-setpoint';

describe('evaluateCaOxygenSetpoint', () => {
  it('approves nominal ca_oxygen_setpoint_score values inside [1.5, 3.0] pct_o2', () => {
    const ok = evaluateCaOxygenSetpoint({ entityKey: 'coldstorage-101', observedMetric: 2.25 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 3.0 and rejects negative inputs', () => {
    const over = evaluateCaOxygenSetpoint({ entityKey: 'coldstorage-102', observedMetric: 8.0 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateCaOxygenSetpoint({ entityKey: '', observedMetric: 2.25 })).toThrow('entityKey');
    expect(() => evaluateCaOxygenSetpoint({ entityKey: 'coldstorage-103', observedMetric: -1 })).toThrow('ca_oxygen_setpoint_score');
  });
});
