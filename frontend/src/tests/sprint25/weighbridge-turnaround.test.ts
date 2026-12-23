import { evaluateWeighbridgeTurnaround } from '../../modules/sprint25/weighbridge-turnaround';

describe('evaluateWeighbridgeTurnaround', () => {
  it('approves nominal weighbridge_turnaround_score values inside [5, 35] minutes', () => {
    const ok = evaluateWeighbridgeTurnaround({ entityKey: 'hubs-101', observedMetric: 20.0 });
    expect(ok.compliant).toBe(true);
    expect(ok.headroom).toBeGreaterThanOrEqual(0);
  });

  it('flags out-of-bounds readings above 35 and rejects negative inputs', () => {
    const over = evaluateWeighbridgeTurnaround({ entityKey: 'hubs-102', observedMetric: 42.5 });
    expect(over.compliant).toBe(false);
    expect(() => evaluateWeighbridgeTurnaround({ entityKey: '', observedMetric: 20.0 })).toThrow('entityKey');
    expect(() => evaluateWeighbridgeTurnaround({ entityKey: 'hubs-103', observedMetric: -1 })).toThrow('weighbridge_turnaround_score');
  });
});
